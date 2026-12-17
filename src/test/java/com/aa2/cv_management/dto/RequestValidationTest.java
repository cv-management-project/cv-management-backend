package com.aa2.cv_management.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.enums.Nature;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RequestValidationTest {

    private static final String URL_PREFIX = "https://example.com/";

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.com",
            "http://example.com",
            "https://www.example.fr/profil?id=1#cv",
            "https://sub.domain.example.com:8080/path"
    })
    void website_acceptsValidHttpAndHttpsAddresses(String website) {
        assertTrue(invalidFields(personWithWebsite(website)).isEmpty());
        assertTrue(invalidFields(activityWithWebsite(website)).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",
            "example.com",
            "www.example.com",
            "ftp://example.com",
            "javascript:alert(1)",
            "http://",
            "https://",
            "http:///path",
            "http://.com",
            "http://example",
            "https://exa mple.com"
    })
    void website_rejectsInvalidOrIncompleteAddresses(String website) {
        assertEquals(Set.of("website"), invalidFields(personWithWebsite(website)));
        assertEquals(Set.of("website"), invalidFields(activityWithWebsite(website)));
    }

    @Test
    void website_isOptional() {
        assertTrue(invalidFields(personWithWebsite(null)).isEmpty());
        assertTrue(invalidFields(activityWithWebsite(null)).isEmpty());
    }

    @Test
    void website_acceptsExactly255Characters() {
        String website = urlOfLength(255);

        assertTrue(invalidFields(personWithWebsite(website)).isEmpty());
        assertTrue(invalidFields(activityWithWebsite(website)).isEmpty());
    }

    @Test
    void website_rejects256Characters() {
        String website = urlOfLength(256);

        assertEquals(Set.of("website"), invalidFields(personWithWebsite(website)));
        assertEquals(Set.of("website"), invalidFields(activityWithWebsite(website)));
    }

    @Test
    void password_rejects7Characters() {
        assertEquals(Set.of("password"), invalidFields(personWithPassword("a".repeat(7))));
    }

    @Test
    void password_accepts8Characters() {
        assertTrue(invalidFields(personWithPassword("a".repeat(8))).isEmpty());
    }

    @Test
    void password_isOptionalInTheRequest() {
        assertTrue(invalidFields(personWithPassword(null)).isEmpty());
    }

    @Test
    void birthDate_rejectsToday() {
        PersonRequestDTO person = validPerson();
        person.setBirthDate(LocalDate.now());

        assertEquals(Set.of("birthDate"), invalidFields(person));
    }

    @Test
    void year_rejects1899() {
        assertEquals(Set.of("year"), invalidFields(activityWithYear(1899)));
    }

    @Test
    void year_accepts1900() {
        assertTrue(invalidFields(activityWithYear(1900)).isEmpty());
    }

    @Test
    void year_isRequired() {
        assertEquals(Set.of("year"), invalidFields(activityWithYear(null)));
    }

    @Test
    void validationMessages_areInFrench() {
        String message = validator.validate(personWithWebsite("abc")).iterator().next().getMessage();

        assertEquals(ValidationRules.WEBSITE_MESSAGE, message);
    }

    private Set<String> invalidFields(Object request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private String urlOfLength(int length) {
        return URL_PREFIX + "a".repeat(length - URL_PREFIX.length());
    }

    private PersonRequestDTO validPerson() {
        PersonRequestDTO person = new PersonRequestDTO();
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail("jane.doe@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("password123");
        return person;
    }

    private PersonRequestDTO personWithWebsite(String website) {
        PersonRequestDTO person = validPerson();
        person.setWebsite(website);
        return person;
    }

    private PersonRequestDTO personWithPassword(String password) {
        PersonRequestDTO person = validPerson();
        person.setPassword(password);
        return person;
    }

    private ActivityRequestDTO validActivity() {
        ActivityRequestDTO activity = new ActivityRequestDTO();
        activity.setYear(2024);
        activity.setNature(Nature.PROJET);
        activity.setTitle("Projet personnel");
        return activity;
    }

    private ActivityRequestDTO activityWithWebsite(String website) {
        ActivityRequestDTO activity = validActivity();
        activity.setWebsite(website);
        return activity;
    }

    private ActivityRequestDTO activityWithYear(Integer year) {
        ActivityRequestDTO activity = validActivity();
        activity.setYear(year);
        return activity;
    }
}
