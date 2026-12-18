package com.aa2.cv_management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.dto.ValidationRules;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.security.JwtService;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.Year;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ValidationIntegrationTest {

    private static final String URL_PREFIX = "https://example.com/";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private JwtService jwtService;

    private Person currentPerson;
    private String token;

    @BeforeEach
    void setUp() {
        Person person = new Person();
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail("validation.user@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("encoded-password");
        currentPerson = personRepository.save(person);
        token = jwtService.generateToken(currentPerson);
    }

    @Test
    void createPerson_withWebsiteOf256Characters_returns400InsteadOf500() throws Exception {
        createPerson(personJson("long.website@example.com", "\"" + urlOfLength(256) + "\"", "\"password123\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.website").value("L'adresse web ne doit pas dépasser 255 caractères."));
    }

    @Test
    void createPerson_withoutPassword_returns400OnPasswordField() throws Exception {
        createPerson(personJson("no.password@example.com", "null", "null"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value(ValidationRules.PASSWORD_REQUIRED_MESSAGE));
    }

    @Test
    void createPerson_withBlankPassword_returns400OnPasswordField() throws Exception {
        createPerson(personJson("blank.password@example.com", "null", "\"   \""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value(ValidationRules.PASSWORD_REQUIRED_MESSAGE));
    }

    @Test
    void createPerson_withEmailWithoutDomainExtension_returns400OnEmailField() throws Exception {
        createPerson(personJson("essai@local", "null", "\"password123\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(ValidationRules.EMAIL_MESSAGE));
    }

    @Test
    void createPerson_withUniversityEmail_returns201() throws Exception {
        createPerson(personJson("prenom.nom@etu.univ-amu.fr", "null", "\"password123\""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("prenom.nom@etu.univ-amu.fr"));
    }

    @Test
    void updateProfile_withEmailWithoutDomainExtension_returns400OnEmailField() throws Exception {
        mockMvc.perform(put("/api/persons/" + currentPerson.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson("essai@local", "null", "null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(ValidationRules.EMAIL_MESSAGE));
    }

    @Test
    void login_withEmailWithoutDomainExtension_returns400OnEmailField() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "essai@local",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(ValidationRules.EMAIL_MESSAGE));
    }

    @Test
    void createActivity_withNextYear_returns400OnYearField() throws Exception {
        mockMvc.perform(post("/api/persons/" + currentPerson.getId() + "/activities")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "year": %d,
                                  "nature": "PROJET",
                                  "title": "Projet de validation"
                                }
                                """.formatted(Year.now().getValue() + 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.year")
                        .value("L'année doit être comprise entre 1900 et l'année en cours."));
    }

    @Test
    void createActivity_withDecimalYear_returns400OnYearField() throws Exception {
        sendActivity(post(activitiesUrl()), "2024.5")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.year").value(ValidationRules.INTEGER_MESSAGE));
    }

    @Test
    void updateActivity_withDecimalYear_returns400OnYearField() throws Exception {
        String created = sendActivity(post(activitiesUrl()), "2024")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number activityId = JsonPath.read(created, "$.id");

        sendActivity(put(activitiesUrl() + "/" + activityId), "2024.5")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.year").value(ValidationRules.INTEGER_MESSAGE));
    }

    private String activitiesUrl() {
        return "/api/persons/" + currentPerson.getId() + "/activities";
    }

    private ResultActions sendActivity(MockHttpServletRequestBuilder request, String year) throws Exception {
        return mockMvc.perform(request
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "year": %s,
                          "nature": "PROJET",
                          "title": "Projet annee"
                        }
                        """.formatted(year)));
    }

    private ResultActions createPerson(String json) throws Exception {
        return mockMvc.perform(post("/api/persons")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String personJson(String email, String website, String password) {
        return """
                {
                  "lastName": "Martin",
                  "firstName": "Paul",
                  "email": "%s",
                  "website": %s,
                  "birthDate": "1995-05-05",
                  "password": %s
                }
                """.formatted(email, website, password);
    }

    private String urlOfLength(int length) {
        return URL_PREFIX + "a".repeat(length - URL_PREFIX.length());
    }
}
