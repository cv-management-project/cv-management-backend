package com.aa2.cv_management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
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
    void seedData_isLoadedWithUsableAccounts() {
        assertEquals(100033, personRepository.count());
        assertEquals(100020, activityRepository.count());

        Person admin = personRepository.findByEmail("admin@example.com").orElseThrow();
        Person thomas = personRepository.findByEmail("thomas.martin@example.com").orElseThrow();
        assertTrue(passwordEncoder.matches("Admin@12345", admin.getPassword()));
        assertTrue(passwordEncoder.matches("Admin@12345", thomas.getPassword()));
        assertFalse(admin.isMustChangePassword());
        assertFalse(thomas.isMustChangePassword());
        assertEquals(5, activityRepository.findByPersonId(admin.getId()).size());
        assertEquals(5, activityRepository.findByPersonId(30L).size());
        assertFalse(personRepository.findById(100033L).orElseThrow().isMustChangePassword());
    }

    @Test
    void newRecords_getIdsAfterSeededData() {
        Person person = new Person();
        person.setLastName("Nouveau");
        person.setFirstName("Test");
        person.setEmail("nouveau.test@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("encoded-password");

        Activity activity = new Activity();
        activity.setYear(2025);
        activity.setNature(Nature.PROJET);
        activity.setTitle("Nouvelle activité");
        activity.setPerson(personRepository.findById(1L).orElseThrow());

        assertEquals(100034L, personRepository.saveAndFlush(person).getId());
        assertEquals(100021L, activityRepository.saveAndFlush(activity).getId());
    }
}
