package com.example.library_management.bean;

import com.example.library_management.dao.TransactionDAO;
import com.example.library_management.model.Transaction;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped; // RequestScoped is fine for a report
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped // Re-loads every time you visit the page
public class ReportBean {

    private List<Transaction> issuedBooks;
    private List<Transaction> overdueBooks;
    
    private TransactionDAO transactionDAO;

    @PostConstruct
    public void init() {
        transactionDAO = new TransactionDAO();
        issuedBooks = transactionDAO.findActive();
        overdueBooks = transactionDAO.findOverdue();
    }

    // --- Getters ---
    public List<Transaction> getIssuedBooks() { return issuedBooks; }
    public List<Transaction> getOverdueBooks() { return overdueBooks; }
}