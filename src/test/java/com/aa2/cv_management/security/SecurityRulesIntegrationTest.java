package com.aa2.cv_management.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.model.entity.Person;
import com.jayway.jsonpath.JsonPath;
import com.aa2.cv_management.dao.PersonRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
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
    void updatingOwnProfile_neverChangesPassword() throws Exception {
        String token = jwtService.generateToken(existingPerson);

        mockMvc.perform(put("/api/persons/" + existingPerson.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lastName": "Doe",
                                  "firstName": "Janet",
                                  "email": "jane.doe@example.com",
                                  "birthDate": "1990-01-01",
                                  "password": "NewPassword1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"))
                .andExpect(jsonPath("$.password").doesNotExist());

        Person savedPerson = personRepository.findById(existingPerson.getId()).orElseThrow();
        assertEquals(encodedPassword, savedPerson.getPassword());
        assertFalse(savedPerson.isMustChangePassword());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"jane.doe@example.com\", \"password\": \"password123\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"jane.doe@example.com\", \"password\": \"NewPassword1\"}"))
                .andExpect(status().isUnauthorized());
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
    void tokenRequiringPasswordChange_onlyAllowsPublicReadsAndPasswordChange() throws Exception {
        Person provisional = savePerson("provisional@example.com");
        provisional.setMustChangePassword(true);
        String token = jwtService.generateToken(provisional);
        String profilePath = "/api/persons/" + provisional.getId();

        mockMvc.perform(post("/api/persons")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(profilePath)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lastName": "Doe",
                                  "firstName": "Jane",
                                  "email": "provisional@example.com",
                                  "birthDate": "1990-01-01",
                                  "password": "bypass-password"
                                }
                                """))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(profilePath)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(profilePath + "/activities")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(profilePath)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void personCreatedByCooptation_mustChangePasswordAtFirstLogin() throws Exception {
        mockMvc.perform(post("/api/persons")
                        .header("Authorization", "Bearer " + jwtService.generateToken(existingPerson))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PERSON_JSON))
                .andExpect(status().isCreated());

        String provisionalToken = token(mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true))
                .andReturn().getResponse().getContentAsString());

        String newToken = token(mockMvc.perform(changePassword(provisionalToken, "password123", "new-password-456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(false))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString());

        Long personId = personRepository.findByEmail("paul.martin@example.com").orElseThrow().getId();
        mockMvc.perform(changePassword(provisionalToken, "new-password-456", "another-password-789"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/persons/" + personId + "/activities")
                        .header("Authorization", "Bearer " + provisionalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/persons/" + personId + "/activities")
                        .header("Authorization", "Bearer " + newToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("new-password-456")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(false));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("password123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_returnsErrorsUnderTheRelatedFields() throws Exception {
        Person provisional = savePerson("provisional@example.com");
        provisional.setMustChangePassword(true);
        String token = jwtService.generateToken(provisional);

        mockMvc.perform(changePassword(token, "wrong-password", "new-password-456"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.currentPassword").isNotEmpty());
        mockMvc.perform(changePassword(token, "password123", "short"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").isNotEmpty());
    }

    @Test
    void changePassword_withoutToken_returns401() throws Exception {
        mockMvc.perform(changePassword(null, "password123", "new-password-456"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_revokesTheTokenBeforeItExpires() throws Exception {
        String token = login("jane.doe@example.com", "password123");
        String profilePath = "/api/persons/" + existingPerson.getId();

        mockMvc.perform(updateProfile(profilePath, token))
                .andExpect(status().isOk());
        mockMvc.perform(logout(token))
                .andExpect(status().isNoContent());

        mockMvc.perform(updateProfile(profilePath, token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post(profilePath + "/activities")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACTIVITY_JSON))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(logout(token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(profilePath))
                .andExpect(status().isOk());
    }

    @Test
    void logout_keepsTheOtherTokensOfThePersonValid() throws Exception {
        String firstToken = login("jane.doe@example.com", "password123");
        String secondToken = login("jane.doe@example.com", "password123");

        mockMvc.perform(logout(firstToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(updateProfile("/api/persons/" + existingPerson.getId(), secondToken))
                .andExpect(status().isOk());
    }

    @Test
    void logout_withoutToken_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_isAllowedWithTokenRequiringPasswordChange() throws Exception {
        Person provisional = savePerson("provisional@example.com");
        provisional.setMustChangePassword(true);
        String token = jwtService.generateToken(provisional);

        mockMvc.perform(logout(token))
                .andExpect(status().isNoContent());

        mockMvc.perform(changePassword(token, "password123", "new-password-456"))
                .andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder logout(String token) {
        return post("/api/auth/logout").header("Authorization", "Bearer " + token);
    }

    private MockHttpServletRequestBuilder updateProfile(String profilePath, String token) {
        return put(profilePath)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "lastName": "Doe",
                          "firstName": "Janet",
                          "email": "jane.doe@example.com",
                          "birthDate": "1990-01-01"
                        }
                        """);
    }

    private String login(String email, String password) throws Exception {
        return token(mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private MockHttpServletRequestBuilder changePassword(String token, String currentPassword, String newPassword) {
        MockHttpServletRequestBuilder request = post("/api/auth/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword": "%s", "newPassword": "%s", "confirmPassword": "%s"}
                        """.formatted(currentPassword, newPassword, newPassword));
        return token == null ? request : request.header("Authorization", "Bearer " + token);
    }

    private String credentials(String password) {
        return """
                {"email": "paul.martin@example.com", "password": "%s"}
                """.formatted(password);
    }

    private String token(String loginResponse) {
        return JsonPath.read(loginResponse, "$.token");
    }

    @Test
    void apiDocumentation_isPublicAndDescribesJwtAuthentication() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/change-password'].post.security").isNotEmpty())
                .andExpect(jsonPath("$.paths['/api/persons'].get.security").doesNotExist());
    }

    @Test
    void h2Console_isDisabledByDefault() throws Exception {
        mockMvc.perform(get("/h2-console/"))
                .andExpect(status().isNotFound());
    }
}
