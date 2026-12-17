package com.aa2.cv_management;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PersonSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ActivityRepository activityRepository;

    private Person alice;

    @BeforeEach
    void setUp() {
        alice = savePerson("Zzsearch", "Alice", "alice.search@example.com");
        saveActivity(alice, 2024, Nature.EXPERIENCE, "Remise 100% garantie");
        saveActivity(alice, 2021, Nature.PROJET, "Projet C++ avancé");
        saveActivity(alice, 2023, Nature.PROJET, "Projet C++ embarqué");
        saveActivity(alice, 2020, Nature.AUTRE, "mot_clé");
        Person bob = savePerson("Zzsearch", "Bob", "bob.search@example.com");
        saveActivity(bob, 2024, Nature.EXPERIENCE, "Remise 1000 garantie");
        saveActivity(bob, 2020, Nature.AUTRE, "motXclé");
        Person carol = savePerson("Zzcarol", "Carol", "carol.search@example.com");
        saveActivity(carol, 2025, Nature.EXPERIENCE, "Développeur Zzjava chez TechSolutions");
        savePerson("Zzjava", "Dave", "dave.search@example.com");
    }

    @Test
    void searchAll_showsTheActivityThatExplainsTheResult() throws Exception {
        search("zzjava", "ALL")
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].email").value("carol.search@example.com"))
                .andExpect(jsonPath("$.content[0].matchedActivity.title").value("Développeur Zzjava chez TechSolutions"))
                .andExpect(jsonPath("$.content[0].matchedActivity.nature").value("EXPERIENCE"))
                .andExpect(jsonPath("$.content[0].matchedActivity.year").value(2025))
                .andExpect(jsonPath("$.content[0].otherMatchedActivities").value(0))
                .andExpect(jsonPath("$.content[1].email").value("dave.search@example.com"))
                .andExpect(jsonPath("$.content[1].matchedActivity").value(nullValue()));
    }

    @Test
    void searchByName_ignoresActivitiesAndReturnsNoMatchedActivity() throws Exception {
        search("zzjava", "NAME")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("dave.search@example.com"))
                .andExpect(jsonPath("$.content[0].matchedActivity").value(nullValue()));
    }

    @Test
    void searchByActivity_ignoresNames() throws Exception {
        search("zzjava", "ACTIVITY")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("carol.search@example.com"));
        search("zzsearch", "ACTIVITY").andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void severalMatchingActivities_returnThePersonOnceWithTheMostRecent() throws Exception {
        search("c++", "ALL")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("alice.search@example.com"))
                .andExpect(jsonPath("$.content[0].matchedActivity.title").value("Projet C++ embarqué"))
                .andExpect(jsonPath("$.content[0].matchedActivity.year").value(2023))
                .andExpect(jsonPath("$.content[0].otherMatchedActivities").value(1));
    }

    @Test
    void percentAndUnderscore_areSearchedLiterally() throws Exception {
        search("100%", "ALL")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].matchedActivity.title").value("Remise 100% garantie"));
        search("mot_clé", "ACTIVITY")
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].matchedActivity.title").value("mot_clé"));
    }

    @Test
    void identicalNames_areSortedByIdForAStablePagination() throws Exception {
        Person first = savePerson("Zzdoublon", "Jean", "jean.1@example.com");
        Person second = savePerson("Zzdoublon", "Jean", "jean.2@example.com");

        search("zzdoublon", "NAME").andExpect(jsonPath("$.content[*].id")
                .value(contains(first.getId().intValue(), second.getId().intValue())));
    }

    @Test
    void withoutQuery_noActivityIsReturned() throws Exception {
        mockMvc.perform(get("/api/persons").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].matchedActivity").value(nullValue()))
                .andExpect(jsonPath("$.content[0].otherMatchedActivities").value(0));
    }

    @Test
    void unknownField_returns400() throws Exception {
        mockMvc.perform(get("/api/persons").param("q", "java").param("field", "EMAIL"))
                .andExpect(status().isBadRequest());
    }

    private ResultActions search(String query, String field) throws Exception {
        return mockMvc.perform(get("/api/persons").param("q", query).param("field", field).param("size", "100"))
                .andExpect(status().isOk());
    }

    private Person savePerson(String lastName, String firstName, String email) {
        Person person = new Person();
        person.setLastName(lastName);
        person.setFirstName(firstName);
        person.setEmail(email);
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("test-password");
        return personRepository.save(person);
    }

    private void saveActivity(Person person, int year, Nature nature, String title) {
        Activity activity = new Activity();
        activity.setPerson(person);
        activity.setYear(year);
        activity.setNature(nature);
        activity.setTitle(title);
        activityRepository.save(activity);
    }
}
