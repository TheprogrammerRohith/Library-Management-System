package com.example.library_management.bean;

import com.example.library_management.dao.BookDAO;
import com.example.library_management.dao.MemberDAO;
import com.example.library_management.dao.TransactionDAO;
import com.example.library_management.model.Book;
import com.example.library_management.model.Member;
import com.example.library_management.model.Transaction;
import com.example.library_management.util.JpaUtil;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors; 

@Named
@ViewScoped
public class TransactionBean implements Serializable {

    private Book selectedBook;
    private Member selectedMember;

    private Transaction selectedTransaction;

    private List<Book> allBooks;
    private List<Member> allMembers;
    
    private List<Transaction> activeTransactions;

    private BookDAO bookDAO;
    private MemberDAO memberDAO;
    private TransactionDAO transactionDAO;

    @PostConstruct
    public void init() {
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();
        transactionDAO = new TransactionDAO();
        
        allBooks = bookDAO.findAll();
        allMembers = memberDAO.findAllWithOverdueStatus();
        activeTransactions = transactionDAO.findActive();
    }

    public List<Book> completeBook(String query) {
        String queryLower = query.toLowerCase();
        
        if (query == null || query.isEmpty()) {
            return allBooks;
        }

        return allBooks.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(queryLower) || 
                             b.getAuthor().toLowerCase().contains(queryLower))
                .collect(Collectors.toList());
    }

    public List<Member> completeMember(String query) {
        String queryLower = query.toLowerCase();

        if (query == null || query.isEmpty()) {
            return allMembers;
        }

        return allMembers.stream()
                .filter(m -> m.getName().toLowerCase().contains(queryLower) ||
                             m.getEmail().toLowerCase().contains(queryLower))
                .collect(Collectors.toList());
    }


    public String issueBook() {
        if (selectedBook == null || selectedMember == null) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select both a book and a member."));
            return null;
        }
        
        if (selectedBook.getStatus() == Book.BookStatus.ISSUED) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Book is already issued."));
            return null; 
        }

        
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Book managedBook = em.merge(selectedBook);
            Member managedMember = em.merge(selectedMember);

            Transaction tx = new Transaction();
            tx.setBook(managedBook);
            tx.setMember(managedMember);
            tx.setIssueDate(LocalDate.now());
            tx.setDueDate(LocalDate.now().plusWeeks(2));

            managedBook.setStatus(Book.BookStatus.ISSUED);

            em.persist(tx);

            em.getTransaction().commit();

            allBooks = bookDAO.findAll(); 
            allMembers = memberDAO.findAllWithOverdueStatus();
            activeTransactions = transactionDAO.findActive();
            selectedBook = null;
            selectedMember = null;
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Book issued successfully."));
            
            return null;
            
        } catch (Exception e) {
            e.printStackTrace(); // Log the error
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Always rollback on error
            }
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Could not issue book. See server logs."));
            return null;
        } finally {
            if (em.isOpen()) {
                em.close(); // Always close the EntityManager
            }
        }
    }

    public String returnBook() {
        // Check if a transaction was actually selected (via f:setPropertyActionListener)
        if (selectedTransaction == null) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "No transaction was selected."));
            return null; // Stay on the page
        }

        // --- REVISED DATABASE LOGIC ---
        EntityManager em = JpaUtil.getEntityManager(); // Get EM once
        try {
            em.getTransaction().begin();

            // 1. THIS IS THE FIX: Get the managed objects first
            // The selectedTransaction is detached, so we must merge it.
            Transaction managedTransaction = em.merge(selectedTransaction);
            Book managedBook = managedTransaction.getBook(); // Get the book from the managed transaction

            // 2. Update Transaction: Set the return date
            managedTransaction.setReturnDate(LocalDate.now());

            // 3. Update Book status:
            managedBook.setStatus(Book.BookStatus.AVAILABLE);

            // 4. Commit the changes
            em.getTransaction().commit();

            // 5. Reset and reload data for the UI
            allBooks = bookDAO.findAll(); // Refresh all books list
            allMembers = memberDAO.findAllWithOverdueStatus(); // Refresh members (overdue status might have changed)
            activeTransactions = transactionDAO.findActive(); // Refresh the list of active loans
            selectedTransaction = null; // Clear the selection

            // Add a success message
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Book returned successfully."));

            // Stay on the same page (which will now show the updated table)
            return null;

        } catch (Exception e) {
            e.printStackTrace(); // Log the error
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Always rollback on error
            }
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Could not return book. See server logs."));
            return null; // Stay on the page on error
        } finally {
            if (em.isOpen()) {
                em.close(); // Always close the EntityManager
            }
        }
    }

    

    // --- GETTERS AND SETTERS ---
    
    public Book getSelectedBook() { return selectedBook; }
    public void setSelectedBook(Book selectedBook) { this.selectedBook = selectedBook; }
    
    public Member getSelectedMember() { return selectedMember; }
    public void setSelectedMember(Member selectedMember) { this.selectedMember = selectedMember; }
    
    public Transaction getSelectedTransaction() { return selectedTransaction; }
    public void setSelectedTransaction(Transaction selectedTransaction) { this.selectedTransaction = selectedTransaction; }
    
    public List<Transaction> getActiveTransactions() { return activeTransactions; }
}