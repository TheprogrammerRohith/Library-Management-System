package com.example.library_management.dao;

import com.example.library_management.model.Book;
import com.example.library_management.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class BookDAO {

    public void save(Book book) {
        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(book);
        em.getTransaction().commit();
        em.close();
    }

    public void update(Book book) {
        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.merge(book);
        em.getTransaction().commit();
        em.close();
    }

    public Book findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        Book book = em.find(Book.class, id);
        em.close();
        return book;
    }

    public List<Book> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Book> books = em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
        em.close();
        return books;
    }

    public List<Book> findAvailable() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Book> books = em.createQuery("SELECT b FROM Book b WHERE b.status = :status", Book.class)
                            .setParameter("status", Book.BookStatus.AVAILABLE)
                            .getResultList();
        em.close();
        return books;
    }

    public List<Book> search(String query) {
        EntityManager em = JpaUtil.getEntityManager();
        // This query searches by title OR author
        String jpql = "SELECT b FROM Book b WHERE LOWER(b.title) LIKE :query OR LOWER(b.author) LIKE :query";
        List<Book> books = em.createQuery(jpql, Book.class)
                            // Add wildcards for a 'contains' search
                            .setParameter("query", "%" + query.toLowerCase() + "%")
                            .getResultList();
        em.close();
        return books;
    }
}