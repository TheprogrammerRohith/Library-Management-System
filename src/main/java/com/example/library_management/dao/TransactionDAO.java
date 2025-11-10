package com.example.library_management.dao;

import com.example.library_management.model.Transaction;
import com.example.library_management.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

public class TransactionDAO {

    public void save(Transaction transaction) {
        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(transaction);
        em.getTransaction().commit();
        em.close();
    }

    public void update(Transaction transaction) {
        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.merge(transaction);
        em.getTransaction().commit();
        em.close();
    }

    public Transaction findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        Transaction transaction = em.find(Transaction.class, id);
        em.close();
        return transaction;
    }

    public List<Transaction> findActive() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Transaction> tx = em.createQuery("SELECT t FROM Transaction t WHERE t.returnDate IS NULL", Transaction.class)
                                 .getResultList();
        em.close();
        return tx;
    }

    public List<Transaction> findOverdue() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Transaction> tx = em.createQuery("SELECT t FROM Transaction t WHERE t.returnDate IS NULL AND t.dueDate < :today", Transaction.class)
                                 .setParameter("today", LocalDate.now())
                                 .getResultList();
        em.close();
        return tx;
    }

    public long countIssuedByDateRange(LocalDate start, LocalDate end) {
        EntityManager em = JpaUtil.getEntityManager();
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t WHERE t.issueDate >= :start AND t.issueDate <= :end", Long.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        em.close();
        return count;
    }

    public long countReturnedByDateRange(LocalDate start, LocalDate end) {
        EntityManager em = JpaUtil.getEntityManager();
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t WHERE t.returnDate >= :start AND t.returnDate <= :end", Long.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        em.close();
        return count;
    }

    public long countOverdue() {
        EntityManager em = JpaUtil.getEntityManager();
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t WHERE t.returnDate IS NULL AND t.dueDate < :today", Long.class)
                .setParameter("today", LocalDate.now())
                .getSingleResult();
        em.close();
        return count;
    }

    public long countOnTimeReturns() {
        EntityManager em = JpaUtil.getEntityManager();
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t WHERE t.returnDate IS NOT NULL AND t.returnDate <= t.dueDate", Long.class)
                .getSingleResult();
        em.close();
        return count;
    }

    public long countLateReturns() {
        EntityManager em = JpaUtil.getEntityManager();
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t WHERE t.returnDate IS NOT NULL AND t.returnDate > t.dueDate", Long.class)
                .getSingleResult();
        em.close();
        return count;
    }

    public List<Object[]> getMemberBorrowCounts() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Object[]> results = em.createQuery(
                "SELECT t.member.name, COUNT(t.id) FROM Transaction t GROUP BY t.member.name ORDER BY COUNT(t.id) DESC", Object[].class)
                .getResultList();
        em.close();
        return results;
    }
    
}