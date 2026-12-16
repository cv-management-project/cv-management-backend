package com.aa2.cv_management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.entity.Activity;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.enums.Nature;
import com.aa2.cv_management.repository.ActivityRepository;
import com.aa2.cv_management.repository.PersonRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.sql.init.mode=always")
@Transactional
class SeedDataIntegrationTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void seedData_isLoaded() {
        assertEquals(100033, personRepository.count());
        assertEquals(100010, activityRepository.count());
    }

    @Test
    void seededAccounts_canLoginWithKnownPassword() {
        Person admin = personRepository.findByEmail("admin@example.com").orElseThrow();
        Person thomas = personRepository.findByEmail("thomas.martin@example.com").orElseThrow();

        assertTrue(passwordEncoder.matches("Admin@12345", admin.getPassword()));
        assertTrue(passwordEncoder.matches("Admin@12345", thomas.getPassword()));
    }

    @Test
    void newPerson_getsIdAfterSeededPersons() {
        Person person = new Person();
        person.setLastName("Nouveau");
        person.setFirstName("Test");
        person.setEmail("nouveau.test@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("encoded-password");

        Person saved = personRepository.saveAndFlush(person);

        assertEquals(100034L, saved.getId());
    }

    @Test
    void newActivity_getsIdAfterSeededActivities() {
        Activity activity = new Activity();
        activity.setYear(2025);
        activity.setNature(Nature.PROJET);
        activity.setTitle("Nouvelle activité");
        activity.setPerson(personRepository.findById(1L).orElseThrow());

        Activity saved = activityRepository.saveAndFlush(activity);

        assertEquals(100011L, saved.getId());
    }
}
