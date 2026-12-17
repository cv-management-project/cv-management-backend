package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@SpringBootTest
class ActivityTransactionRollbackTest {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private PersonRepository personRepository;

    @MockitoSpyBean
    private ModelMapper modelMapper;

    private Person person;

    @BeforeEach
    void setUp() {
        person = personRepository.save(createPerson());
        doThrow(new IllegalStateException("Simulated failure after the write"))
                .when(modelMapper).map(any(Activity.class), eq(ActivityResponseDTO.class));
    }

    @AfterEach
    void cleanUp() {
        activityRepository.deleteAll(activityRepository.findByPersonId(person.getId()));
        personRepository.deleteById(person.getId());
    }

    @Test
    void createActivity_isRolledBackWhenAnExceptionOccursAfterTheInsert() {
        assertThrows(IllegalStateException.class,
                () -> activityService.createActivity(person.getId(), request("Activité annulée"), person.getId()));

        ArgumentCaptor<Activity> inserted = ArgumentCaptor.forClass(Activity.class);
        verify(modelMapper).map(inserted.capture(), eq(ActivityResponseDTO.class));
        assertNotNull(inserted.getValue().getId());
        assertTrue(activityRepository.findByPersonId(person.getId()).isEmpty());
    }

    @Test
    void updateActivity_isRolledBackWhenAnExceptionOccursAfterTheUpdate() {
        Activity existing = activityRepository.save(createActivity("Titre d'origine"));

        assertThrows(IllegalStateException.class,
                () -> activityService.updateActivity(person.getId(), existing.getId(), request("Titre annulé"),
                        person.getId()));

        Activity reloaded = activityRepository.findById(existing.getId()).orElseThrow();
        assertEquals("Titre d'origine", reloaded.getTitle());
    }

    private Person createPerson() {
        Person newPerson = new Person();
        newPerson.setLastName("Rollback");
        newPerson.setFirstName("Test");
        newPerson.setEmail("rollback.test@example.com");
        newPerson.setBirthDate(LocalDate.of(1990, 1, 1));
        newPerson.setPassword("encoded-password");
        return newPerson;
    }

    private Activity createActivity(String title) {
        Activity activity = new Activity();
        activity.setYear(2023);
        activity.setNature(Nature.EXPERIENCE);
        activity.setTitle(title);
        activity.setPerson(person);
        return activity;
    }

    private ActivityRequestDTO request(String title) {
        ActivityRequestDTO request = new ActivityRequestDTO();
        request.setYear(2024);
        request.setNature(Nature.PROJET);
        request.setTitle(title);
        return request;
    }
}
