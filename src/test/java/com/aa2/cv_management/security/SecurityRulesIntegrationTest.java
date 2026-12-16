package com.aa2.cv_management.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.repository.PersonRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityRulesIntegrationTest {

    private static final String NEW_PERSON_JSON = """
            {
              "lastName": "Martin",
              "firstName": "Paul",
              "email": "paul.martin@example.com",
              "birthDate": "1995-05-05",
              "password": "password123"
            }
            """;

    private static final String ACTIVITY_JSON = """
            {
              "year": 2024,
              "nature": "PROJET",
              "title": "Projet personnel"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private static String encodedPassword;

    private Person existingPerson;

    @BeforeEach
    void setUp() {
        if (encodedPassword == null) {
            encodedPassword = passwordEncoder.encode("password123");
        }
        existingPerson = savePerson("jane.doe@example.com");
    }

    private Person savePerson(String email) {
        Person person = new Person();
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail(email);
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword(encodedPassword);
        return personRepository.save(person);
    }

    @Test
    void readingPersons_isPublic() throws Exception {
        mockMvc.perform(get("/api/persons"))
                .andExpect(status().isOk());
    }

    @Test
    void login_isPublicAndReturnsToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "jane.doe@example.com", "password": "password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.personId").value(existingPerson.getId()));
    }

    @Test
    void login_withWrongPassword_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "jane.doe@example.com", "password": "wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingPerson_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/api/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingPerson_withInvalidToken_returns401() throws Exception {
        mockMvc.perform(post("/api/persons")
                        .header("Authorization", "Bearer not-a-real-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updatingOwnProfile_returns200() throws Exception {
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(put("/api/persons/" + existingPerson.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lastName": "Doe",
                                  "firstName": "Janet",
                                  "email": "jane.doe@example.com",
                                  "birthDate": "1990-01-01"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"));
    }

    @Test
    void updatingAnotherProfile_returns403() throws Exception {
        Person otherPerson = savePerson("other@example.com");
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(put("/api/persons/" + otherPerson.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lastName": "Hacked",
                                  "firstName": "Hacked",
                                  "email": "other@example.com",
                                  "birthDate": "1990-01-01"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deletingAnotherProfile_returns403() throws Exception {
        Person otherPerson = savePerson("other@example.com");
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(delete("/api/persons/" + otherPerson.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void addingActivityToOwnCv_returns201() throws Exception {
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(post("/api/persons/" + existingPerson.getId() + "/activities")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void addingActivityToAnotherCv_returns403() throws Exception {
        Person otherPerson = savePerson("other@example.com");
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(post("/api/persons/" + otherPerson.getId() + "/activities")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void addingActivity_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/api/persons/" + existingPerson.getId() + "/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingPerson_withValidToken_returns201() throws Exception {
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(post("/api/persons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("paul.martin@example.com"));
    }

    @Test
    void creatingPerson_withTokenOfDeletedPerson_returns401() throws Exception {
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(delete("/api/persons/" + existingPerson.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/persons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isUnauthorized());

        assertFalse(personRepository.existsByEmail("paul.martin@example.com"));
    }

    @Test
    void h2Console_isDisabledByDefault() throws Exception {
        mockMvc.perform(get("/h2-console/"))
                .andExpect(status().isNotFound());
    }
}
