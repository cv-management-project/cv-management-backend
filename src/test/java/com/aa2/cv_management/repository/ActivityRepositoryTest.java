package com.aa2.cv_management.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.entity.Activity;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.enums.Nature;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.auto_quote_keyword=true")
class ActivityRepositoryTest {

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private PersonRepository personRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void saveActivity_generatesId() {
        Person person = personRepository.saveAndFlush(createPerson());
        Activity savedActivity = activityRepository.saveAndFlush(createActivity(person));

        assertNotNull(savedActivity.getId());
    }

    @Test
    void findById_returnsSavedActivity() {
        Person person = personRepository.saveAndFlush(createPerson());
        Activity savedActivity = activityRepository.saveAndFlush(createActivity(person));

        Activity foundActivity = activityRepository.findById(savedActivity.getId()).orElseThrow();

        assertEquals(savedActivity.getId(), foundActivity.getId());
        assertEquals(savedActivity.getTitle(), foundActivity.getTitle());
    }

    @Test
    void findAll_returnsAllSavedActivities() {
        Person person = personRepository.saveAndFlush(createPerson());
        activityRepository.saveAndFlush(createActivity(person));
        activityRepository.saveAndFlush(createActivity(person));

        List<Activity> activities = activityRepository.findAll();

        assertEquals(2, activities.size());
    }

    @Test
    void updateActivity_persistsChangedInformation() {
        Person person = personRepository.saveAndFlush(createPerson());
        Activity activity = activityRepository.saveAndFlush(createActivity(person));
        activity.setTitle("Updated CV activity");
        activity.setYear(2025);
        activityRepository.saveAndFlush(activity);
        entityManager.clear();

        Activity updatedActivity = activityRepository.findById(activity.getId()).orElseThrow();

        assertEquals("Updated CV activity", updatedActivity.getTitle());
        assertEquals(2025, updatedActivity.getYear());
    }

    @Test
    void deleteActivity_removesItFromRepository() {
        Person person = personRepository.saveAndFlush(createPerson());
        Activity activity = activityRepository.saveAndFlush(createActivity(person));
        Long activityId = activity.getId();

        activityRepository.delete(activity);
        activityRepository.flush();

        assertFalse(activityRepository.existsById(activityId));
    }

    @Test
    void findByPersonId_returnsActivitiesOfPerson() {
        Person firstPerson = personRepository.saveAndFlush(createPerson());
        Person secondPerson = personRepository.saveAndFlush(createPerson());
        activityRepository.saveAndFlush(createActivity(firstPerson));
        activityRepository.saveAndFlush(createActivity(firstPerson));
        activityRepository.saveAndFlush(createActivity(secondPerson));

        List<Activity> activities = activityRepository.findByPersonId(firstPerson.getId());

        assertEquals(2, activities.size());
        assertTrue(activities.stream().allMatch(
                activity -> activity.getPerson().getId().equals(firstPerson.getId())));
    }

    private Person createPerson() {
        Person person = new Person();
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail("person-" + UUID.randomUUID() + "@example.com");
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("test-password");
        return person;
    }

    private Activity createActivity(Person person) {
        Activity activity = new Activity();
        activity.setYear(2024);
        activity.setNature(Nature.EXPERIENCE);
        activity.setTitle("CV activity");
        activity.setPerson(person);
        return activity;
    }
}
