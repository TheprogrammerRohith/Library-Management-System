package com.example.library_management.dao;

import com.example.library_management.model.Member;
import com.example.library_management.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public class MemberDAO {

    public void save(Member member) {
        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(member);
        em.getTransaction().commit();
        em.close();
    }

    public Member findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        Member member = em.find(Member.class, id);
        em.close();
        return member;
    }

    public List<Member> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        List<Member> members = em.createQuery("SELECT m FROM Member m", Member.class).getResultList();
        em.close();
        return members;
    }
    public List<Member> search(String query) {
        EntityManager em = JpaUtil.getEntityManager();
        // This query searches by name OR email
        String jpql = "SELECT m FROM Member m WHERE LOWER(m.name) LIKE :query OR LOWER(m.email) LIKE :query";
        List<Member> members = em.createQuery(jpql, Member.class)
                            .setParameter("query", "%" + query.toLowerCase() + "%")
                            .getResultList();
        em.close();
        return members;
    }
    public List<Member> findAllWithOverdueStatus() {
        EntityManager em = JpaUtil.getEntityManager();
        
        try {
            // 1. Get all members
            List<Member> allMembers = em.createQuery("SELECT m FROM Member m", Member.class).getResultList();

            // 2. Get a Set of all Member IDs who have overdue books
            String jpqlOverdue = "SELECT DISTINCT t.member.id FROM Transaction t WHERE t.returnDate IS NULL AND t.dueDate < :today";
            Set<Long> overdueMemberIds = em.createQuery(jpqlOverdue, Long.class)
                                           .setParameter("today", LocalDate.now())
                                           .getResultStream()
                                           .collect(Collectors.toSet());
            
            // 3. Mark the members who are in the set
            for (Member member : allMembers) {
                if (overdueMemberIds.contains(member.getId())) {
                    member.setHasOverdue(true);
                } else {
                    member.setHasOverdue(false); // Ensure it's false otherwise
                }
            }
            
            return allMembers;
            
        } finally {
            em.close();
        }
    }
}