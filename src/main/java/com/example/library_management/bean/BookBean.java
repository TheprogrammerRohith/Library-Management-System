package com.example.library_management.bean;

import com.example.library_management.dao.BookDAO;
import com.example.library_management.model.Book;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class BookBean implements Serializable {

    private Book book;
    private BookDAO bookDAO;
    private List<Book> books;

    @PostConstruct
    public void init() {
        book = new Book();
        book.setStatus(Book.BookStatus.AVAILABLE); // Default
        bookDAO = new BookDAO();
        loadBooks();
    }

    private void loadBooks() {
        books = bookDAO.findAll();
    }

    public String save() {
        try {
            bookDAO.save(book);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Book added successfully."));
            // Reset for next entry
            book = new Book(); 
            book.setStatus(Book.BookStatus.AVAILABLE);
            loadBooks(); // Refresh the list
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Could not save book. ISBN might be duplicated."));
        }
        return null; // Stay on the same page
    }

    // --- Getters and Setters ---
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public List<Book> getBooks() { return books; }
}