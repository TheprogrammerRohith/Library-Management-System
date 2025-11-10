package com.example.library_management.util;

import com.example.library_management.dao.BookDAO;
import com.example.library_management.dao.MemberDAO;
import com.example.library_management.dao.TransactionDAO;
import com.example.library_management.model.Book;
import com.example.library_management.model.Member;
import com.example.library_management.model.Transaction;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.time.LocalDate;

@WebListener
public class DataInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Checking for initial data...");
        BookDAO bookDAO = new BookDAO();
        MemberDAO memberDAO = new MemberDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        // Only run if databases are empty
        if (memberDAO.findAll().isEmpty() && bookDAO.findAll().isEmpty()) {
            System.out.println("Seeding database with rich history...");
            LocalDate today = LocalDate.now();

            // 1. Create Members
            Member m1 = new Member(); m1.setName("Alice Johnson"); m1.setEmail("alice@example.com");
            Member m2 = new Member(); m2.setName("Bob Smith"); m2.setEmail("bob@example.com");
            Member m3 = new Member(); m3.setName("Charlie Brown"); m3.setEmail("charlie@example.com");
            memberDAO.save(m1); memberDAO.save(m2); memberDAO.save(m3);

            // 2. Create Books
            Book b1 = createBook(bookDAO, "The Great Gatsby", "F. Scott Fitzgerald", "9780743273565");
            Book b2 = createBook(bookDAO, "To Kill a Mockingbird", "Harper Lee", "9780061120084");
            Book b3 = createBook(bookDAO, "1984", "George Orwell", "9780451524935");
            Book b4 = createBook(bookDAO, "The Catcher in the Rye", "J.D. Salinger", "9780316769488");
            Book b5 = createBook(bookDAO, "Dune", "Frank Herbert", "9780441172719");
            Book b6 = createBook(bookDAO, "Moby Dick", "Herman Melville", "9781503280786");
            
            // 3. Create Transactions
            
            // --- Alice (Good, on-time user) ---
            // Tx 1: Returned (on time)
            createTransaction(transactionDAO, b1, m1, today.minusDays(30), today.minusDays(16), today.minusDays(17));
            // Tx 2: Returned (on time, today)
            createTransaction(transactionDAO, b2, m1, today.minusDays(10), today, today);
            // Tx 3: Currently Issued (on time)
            createTransaction(transactionDAO, b3, m1, today.minusDays(2), today.plusDays(12), null);
            
            // --- Bob (Average user) ---
            // Tx 4: Returned (late)
            createTransaction(transactionDAO, b4, m2, today.minusDays(20), today.minusDays(6), today.minusDays(2));
            // Tx 5: Currently Issued (on time, issued today)
            createTransaction(transactionDAO, b5, m2, today, today.plusDays(14), null);
            
            // --- Charlie (Bad, late user) ---
            // Tx 6: Returned (very late)
            createTransaction(transactionDAO, b1, m3, today.minusDays(60), today.minusDays(46), today.minusDays(30));
            // Tx 7: Currently Issued (OVERDUE)
            createTransaction(transactionDAO, b6, m3, today.minusDays(40), today.minusDays(26), null);
            
            // Update book statuses based on transactions
            b1.setStatus(Book.BookStatus.AVAILABLE); bookDAO.update(b1);
            b2.setStatus(Book.BookStatus.AVAILABLE); bookDAO.update(b2);
            b3.setStatus(Book.BookStatus.ISSUED); bookDAO.update(b3);
            b4.setStatus(Book.BookStatus.AVAILABLE); bookDAO.update(b4);
            b5.setStatus(Book.BookStatus.ISSUED); bookDAO.update(b5);
            b6.setStatus(Book.BookStatus.ISSUED); bookDAO.update(b6);
        }
        System.out.println("Data check complete.");
    }

    // Helper methods for cleaner data creation
    private Book createBook(BookDAO dao, String title, String author, String isbn) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setIsbn(isbn);
        b.setStatus(Book.BookStatus.AVAILABLE); // Initial status
        dao.save(b);
        return b;
    }

    private void createTransaction(TransactionDAO dao, Book book, Member member, 
                                   LocalDate issueDate, LocalDate dueDate, LocalDate returnDate) {
        Transaction tx = new Transaction();
        tx.setBook(book);
        tx.setMember(member);
        tx.setIssueDate(issueDate);
        tx.setDueDate(dueDate);
        tx.setReturnDate(returnDate); // Will be null if not returned
        dao.save(tx);
    }
}