package com.aa2.cv_management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.repository.PersonRepository;
import com.aa2.cv_management.security.JwtService;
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
                .andExpect(jsonPath("$.errors.password").value("Le mot de passe est obligatoire."));
    }

    @Test
    void updatePerson_withoutPassword_keepsPasswordAndReturns200() throws Exception {
        mockMvc.perform(put("/api/persons/" + currentPerson.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personJson("validation.user@example.com", "null", "null")))
                .andExpect(status().isOk());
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
