package com.example.library_management.converter;

import com.example.library_management.dao.BookDAO;
import com.example.library_management.model.Book;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter(value = "bookConverter", forClass = Book.class)
public class BookConverter implements Converter {

    // In a real app, you'd inject this. For simplicity, we create one.
    private BookDAO bookDAO = new BookDAO();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return bookDAO.findById(Long.valueOf(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Book) {
            return String.valueOf(((Book) value).getId());
        }
        return "";
    }
}