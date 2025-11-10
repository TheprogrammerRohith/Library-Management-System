package com.example.library_management.converter;

import com.example.library_management.dao.MemberDAO;
import com.example.library_management.model.Member;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter(value = "memberConverter", forClass = Member.class)
public class MemberConverter implements Converter {

    private MemberDAO memberDAO = new MemberDAO();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return memberDAO.findById(Long.valueOf(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Member) {
            return String.valueOf(((Member) value).getId());
        }
        return "";
    }
}