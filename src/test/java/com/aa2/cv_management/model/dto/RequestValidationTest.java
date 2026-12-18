package com.aa2.cv_management.model.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.auth.ChangePasswordRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonCreateRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonRequestDTO;
import com.aa2.cv_management.model.enums.Nature;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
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

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void password_isRequiredInTheRequest(String password) {
        assertEquals(Set.of(ValidationRules.PASSWORD_REQUIRED_MESSAGE), messages(personWithPassword(password)));
    }

    @Test
    void createRequest_keepsTheProfileConstraints() {
        assertEquals(Set.of("lastName", "firstName", "email", "birthDate", "password"),
                invalidFields(new PersonCreateRequestDTO()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "nom@exemple.com",
            "prenom.nom@etu.univ-amu.fr",
            "  Prenom.Nom@Etu.Univ-Amu.FR  "
    })
    void email_acceptsAddressesLikeNameAtDomainDotExtension(String email) {
        assertTrue(invalidFields(personWithEmail(email)).isEmpty());
        assertTrue(invalidFields(loginWithEmail(email)).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "essai@local",
            "essai",
            "essai@",
            "@exemple.com",
            "essai@exemple.",
            "es sai@exemple.com",
            "essai@@exemple.com"
    })
    void email_rejectsInvalidAddresses(String email) {
        assertEquals(Set.of("email"), invalidFields(personWithEmail(email)));
        assertEquals(Set.of("email"), invalidFields(loginWithEmail(email)));
    }

    @Test
    void email_distinguishesMissingAddressFromInvalidAddress() {
        assertEquals(Set.of(ValidationRules.EMAIL_REQUIRED_MESSAGE), messages(personWithEmail("   ")));
        assertEquals(Set.of(ValidationRules.EMAIL_REQUIRED_MESSAGE), messages(loginWithEmail("   ")));
        assertEquals(Set.of(ValidationRules.EMAIL_MESSAGE), messages(personWithEmail("essai@local")));
        assertEquals(Set.of(ValidationRules.EMAIL_MESSAGE), messages(loginWithEmail("essai@local")));
    }

    @Test
    void changePassword_requiresAllFieldsAndAtLeast8CharactersForTheNewPassword() {
        assertEquals(Set.of("currentPassword", "newPassword", "confirmPassword"),
                invalidFields(new ChangePasswordRequestDTO()));

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("provisional");
        request.setNewPassword("a".repeat(7));
        request.setConfirmPassword("a".repeat(7));
        assertEquals(Set.of("newPassword"), invalidFields(request));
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

    private Set<String> messages(Object request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toSet());
    }

    private PersonRequestDTO personWithEmail(String email) {
        PersonRequestDTO person = validPerson();
        person.setEmail(email);
        return person;
    }

    private LoginRequestDTO loginWithEmail(String email) {
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail(email);
        login.setPassword("Admin@12345");
        return login;
    }

    private String urlOfLength(int length) {
        return URL_PREFIX + "a".repeat(length - URL_PREFIX.length());
    }

    private PersonRequestDTO validPerson() {
        return fillProfile(new PersonRequestDTO());
    }

    private <T extends PersonRequestDTO> T fillProfile(T person) {
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail("jane.doe@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        return person;
    }

    private PersonRequestDTO personWithWebsite(String website) {
        PersonRequestDTO person = validPerson();
        person.setWebsite(website);
        return person;
    }

    private PersonCreateRequestDTO personWithPassword(String password) {
        PersonCreateRequestDTO person = fillProfile(new PersonCreateRequestDTO());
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
