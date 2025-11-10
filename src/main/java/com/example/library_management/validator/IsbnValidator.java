package com.example.library_management.validator;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator("isbnValidator")
public class IsbnValidator implements Validator {

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        String isbn = value.toString();

        // Basic check: must be 10 or 13 digits
        if (!isbn.matches("^\\d{10}$") && !isbn.matches("^\\d{13}$")) {
            FacesMessage msg = new FacesMessage("ISBN validation failed.", "ISBN must be 10 or 13 digits.");
            msg.setSeverity(FacesMessage.SEVERITY_ERROR);
            throw new ValidatorException(msg);
        }
    }
}