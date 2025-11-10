package com.example.library_management.bean;

import com.example.library_management.dao.MemberDAO;
import com.example.library_management.model.Member;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class MemberBean implements Serializable {

    private Member member;
    private MemberDAO memberDAO;
    private List<Member> members;

    @PostConstruct
    public void init() {
        member = new Member();
        memberDAO = new MemberDAO();
        loadMembers();
    }

    private void loadMembers() {
        members = memberDAO.findAll();
    }

    public String save() {
        try {
            memberDAO.save(member);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Member added successfully."));
            member = new Member(); // Reset
            loadMembers(); // Refresh list
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Could not save member. Email might be duplicated."));
        }
        return null;
    }

    // --- Getters and Setters ---
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public List<Member> getMembers() { return members; }
}