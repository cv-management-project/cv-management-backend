package com.aa2.cv_management.model.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonCreateRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonRequestDTO;
import org.junit.jupiter.api.Test;

class NormalizationTest {

    @Test
    void personNames_areTrimmedButKeepCaseAccentsAndInnerSpaces() {
        PersonRequestDTO person = new PersonRequestDTO();
        person.setLastName("  De La Fontaine  ");
        person.setFirstName("\tÉlodie Marie ");

        assertEquals("De La Fontaine", person.getLastName());
        assertEquals("Élodie Marie", person.getFirstName());
    }

    @Test
    void personEmail_isTrimmedAndLowercased() {
        PersonRequestDTO person = new PersonRequestDTO();
        person.setEmail("  Jane.DOE@Example.COM ");

        assertEquals("jane.doe@example.com", person.getEmail());
    }

    @Test
    void loginEmail_isTrimmedAndLowercased() {
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail(" Jane.DOE@Example.COM  ");

        assertEquals("jane.doe@example.com", login.getEmail());
    }

    @Test
    void blankEmail_isTreatedAsMissing() {
        PersonRequestDTO person = new PersonRequestDTO();
        person.setEmail("   ");

        assertNull(person.getEmail());
    }

    @Test
    void activityTitle_isTrimmedButKeepsCaseAccentsAndInnerSpaces() {
        ActivityRequestDTO activity = new ActivityRequestDTO();
        activity.setTitle("  Développeur Java  Senior ");

        assertEquals("Développeur Java  Senior", activity.getTitle());
    }

    @Test
    void passwords_areNeverModified() {
        PersonCreateRequestDTO person = new PersonCreateRequestDTO();
        person.setPassword("  Mot De Passe  ");
        LoginRequestDTO login = new LoginRequestDTO();
        login.setPassword("  Mot De Passe  ");

        assertEquals("  Mot De Passe  ", person.getPassword());
        assertEquals("  Mot De Passe  ", login.getPassword());
    }

    @Test
    void nullValues_stayNull() {
        PersonRequestDTO person = new PersonRequestDTO();
        person.setLastName(null);
        person.setEmail(null);
        ActivityRequestDTO activity = new ActivityRequestDTO();
        activity.setTitle(null);

        assertNull(person.getLastName());
        assertNull(person.getEmail());
        assertNull(activity.getTitle());
    }
}
