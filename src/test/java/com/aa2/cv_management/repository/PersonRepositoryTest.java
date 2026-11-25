package com.aa2.cv_management.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aa2.cv_management.entity.Person;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void savePerson_generatesId() {
        Person savedPerson = personRepository.saveAndFlush(createPerson("save@example.com"));

        assertNotNull(savedPerson.getId());
    }

    @Test
    void findById_returnsSavedPerson() {
        Person savedPerson = personRepository.saveAndFlush(createPerson("find@example.com"));

        var foundPerson = personRepository.findById(savedPerson.getId());

        assertTrue(foundPerson.isPresent());
        assertEquals("find@example.com", foundPerson.get().getEmail());
    }

    @Test
    void findAll_returnsAllSavedPeople() {
        personRepository.saveAndFlush(createPerson("first@example.com"));
        personRepository.saveAndFlush(createPerson("second@example.com"));

        List<Person> people = personRepository.findAll();

        assertEquals(2, people.size());
    }

    @Test
    void updatePerson_persistsChangedInformation() {
        Person person = personRepository.saveAndFlush(createPerson("update@example.com"));
        person.setFirstName("Updated");
        person.setEmail("updated@example.com");
        personRepository.saveAndFlush(person);
        entityManager.clear();

        Person updatedPerson = personRepository.findById(person.getId()).orElseThrow();

        assertEquals("Updated", updatedPerson.getFirstName());
        assertEquals("updated@example.com", updatedPerson.getEmail());
    }

    @Test
    void deletePerson_removesItFromRepository() {
        Person person = personRepository.saveAndFlush(createPerson("delete@example.com"));
        Long personId = person.getId();

        personRepository.delete(person);
        personRepository.flush();

        assertFalse(personRepository.existsById(personId));
    }

    @Test
    void existsByEmail_checksExistingAndMissingEmails() {
        personRepository.saveAndFlush(createPerson("exists@example.com"));

        assertTrue(personRepository.existsByEmail("exists@example.com"));
        assertFalse(personRepository.existsByEmail("missing@example.com"));
    }

    private Person createPerson(String email) {
        Person person = new Person();
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail(email);
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("test-password");
        return person;
    }
}
