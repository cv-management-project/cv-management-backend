package com.aa2.cv_management.exception;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aa2.cv_management.entity.Activity;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.enums.Nature;
import com.aa2.cv_management.repository.ActivityRepository;
import com.aa2.cv_management.repository.PersonRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;

@DataJpaTest
class UniqueConstraintTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ActivityRepository activityRepository;

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void sameEmailTwice_returns409() {
        personRepository.saveAndFlush(createPerson("Doe", "same@example.com"));

        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class,
                () -> personRepository.saveAndFlush(createPerson("Doe", "same@example.com")));
        ProblemDetail problem = handler.handleDataIntegrityViolation(exception);

        assertEquals(409, problem.getStatus());
    }

    @Test
    void otherIntegrityViolation_isNotTurnedInto409() {
        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class,
                () -> personRepository.saveAndFlush(createPerson(null, "no-name@example.com")));

        DataIntegrityViolationException rethrown = assertThrows(DataIntegrityViolationException.class,
                () -> handler.handleDataIntegrityViolation(exception));

        assertSame(exception, rethrown);
    }

    @Test
    void sameActivityTwiceForSamePerson_returns409() {
        Person jane = personRepository.saveAndFlush(createPerson("Doe", "jane.unique@example.com"));
        activityRepository.saveAndFlush(createActivity(jane));

        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class,
                () -> activityRepository.saveAndFlush(createActivity(jane)));
        ProblemDetail problem = handler.handleDataIntegrityViolation(exception);

        assertEquals(409, problem.getStatus());
        assertEquals(DuplicateActivityException.MESSAGE, problem.getDetail());
    }

    @Test
    void sameActivityForTwoDifferentPersons_isAllowed() {
        Person jane = personRepository.saveAndFlush(createPerson("Doe", "jane.unique@example.com"));
        Person john = personRepository.saveAndFlush(createPerson("Smith", "john.unique@example.com"));
        activityRepository.saveAndFlush(createActivity(jane));

        assertDoesNotThrow(() -> activityRepository.saveAndFlush(createActivity(john)));
    }

    @Test
    void updatingAnActivityWithoutChangingItsKey_isAllowed() {
        Person jane = personRepository.saveAndFlush(createPerson("Doe", "jane.unique@example.com"));
        Activity activity = activityRepository.saveAndFlush(createActivity(jane));
        activity.setDescription("Nouvelle description");

        assertDoesNotThrow(() -> activityRepository.saveAndFlush(activity));
    }

    private Person createPerson(String lastName, String email) {
        Person person = new Person();
        person.setLastName(lastName);
        person.setFirstName("Jane");
        person.setEmail(email);
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("encoded-password");
        return person;
    }

    private Activity createActivity(Person person) {
        Activity activity = new Activity();
        activity.setYear(2024);
        activity.setNature(Nature.EXPERIENCE);
        activity.setTitle("Développeur Java");
        activity.setPerson(person);
        return activity;
    }
}
