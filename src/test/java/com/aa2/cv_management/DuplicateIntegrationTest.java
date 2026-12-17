package com.aa2.cv_management;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
import com.aa2.cv_management.security.JwtService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DuplicateIntegrationTest {

    private static final String PASSWORD = "password123";

    private static String encodedPassword;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @PersistenceContext
    private EntityManager entityManager;

    private Person jane;
    private Person john;

    @BeforeEach
    void setUp() {
        if (encodedPassword == null) {
            encodedPassword = passwordEncoder.encode(PASSWORD);
        }
        jane = savePerson("jane.doe@example.com");
        john = savePerson("john.smith@example.com");
    }

    @Test
    void createPerson_withSameEmailInOtherCaseAndSpaces_returns409() throws Exception {
        send(post("/api/persons"), jane, personJson("  JANE.Doe@Example.COM ", PASSWORD))
                .andExpect(status().isConflict());
    }

    @Test
    void login_ignoresEmailCaseAndSpaces() throws Exception {
        login("  Jane.DOE@EXAMPLE.com ", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personId").value(jane.getId()));
    }

    @Test
    void login_neverTrimsPassword() throws Exception {
        send(post("/api/persons"), jane, personJson("spaces@example.com", "  pass word  "))
                .andExpect(status().isCreated());

        login("spaces@example.com", "  pass word  ").andExpect(status().isOk());
        login("spaces@example.com", "pass word").andExpect(status().isUnauthorized());
    }

    @Test
    void updatePerson_keepingOwnEmailInOtherCase_returns200() throws Exception {
        send(put("/api/persons/" + jane.getId()), jane, personJson(" Jane.Doe@EXAMPLE.com", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));
    }

    @Test
    void updatePerson_withAnotherPersonsEmailInOtherCase_returns409() throws Exception {
        send(put("/api/persons/" + jane.getId()), jane, personJson("John.Smith@Example.com ", null))
                .andExpect(status().isConflict());
    }

    @Test
    void createActivity_withSameValuesInOtherCaseAndSpaces_returns409() throws Exception {
        saveActivity(jane, "Développeur Java");

        send(post(activitiesUrl(jane)), jane, activityJson("  DÉVELOPPEUR java "))
                .andExpect(status().isConflict());
    }

    @Test
    void updateActivity_keepingItsOwnTitle_returns200() throws Exception {
        Activity activity = saveActivity(jane, "Développeur Java");

        send(put(activitiesUrl(jane) + "/" + activity.getId()), jane, activityJson(" Développeur Java "))
                .andExpect(status().isOk());
    }

    @Test
    void updateActivity_toMatchAnotherActivity_returns409() throws Exception {
        saveActivity(jane, "Développeur Java");
        Activity other = saveActivity(jane, "Stage");

        send(put(activitiesUrl(jane) + "/" + other.getId()), jane, activityJson("développeur JAVA"))
                .andExpect(status().isConflict());
    }

    @Test
    void deletingAPerson_alsoDeletesItsActivities() throws Exception {
        saveActivity(jane, "Développeur Java");
        saveActivity(jane, "Stage");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(delete("/api/persons/" + jane.getId())
                        .header("Authorization", "Bearer " + jwtService.generateToken(jane)))
                .andExpect(status().isNoContent());

        entityManager.flush();
        entityManager.clear();
        assertTrue(personRepository.findById(jane.getId()).isEmpty());
        assertTrue(activityRepository.findByPersonId(jane.getId()).isEmpty());
    }

    private ResultActions send(MockHttpServletRequestBuilder request, Person author, String json) throws Exception {
        return mockMvc.perform(request
                .header("Authorization", "Bearer " + jwtService.generateToken(author))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)));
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

    private Activity saveActivity(Person person, String title) {
        Activity activity = new Activity();
        activity.setYear(2024);
        activity.setNature(Nature.EXPERIENCE);
        activity.setTitle(title);
        activity.setPerson(person);
        return activityRepository.save(activity);
    }

    private String activitiesUrl(Person person) {
        return "/api/persons/" + person.getId() + "/activities";
    }

    private String personJson(String email, String password) {
        return """
                {
                  "lastName": "Doe",
                  "firstName": "Jane",
                  "email": "%s",
                  "birthDate": "1990-01-01",
                  "password": %s
                }
                """.formatted(email, password == null ? "null" : "\"" + password + "\"");
    }

    private String activityJson(String title) {
        return """
                {
                  "year": 2024,
                  "nature": "EXPERIENCE",
                  "title": "%s"
                }
                """.formatted(title);
    }
}
