package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.ActivityNotFoundException;
import com.aa2.cv_management.exception.ActivityOwnershipException;
import com.aa2.cv_management.exception.DuplicateActivityException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.model.entity.Activity;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private PersonRepository personRepository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private ActivityService activityService;

    @Test
    void getActivityById_shouldReturnActivityWhenPersonOwnsIt() {
        Person person = createPerson(10L);
        Activity activity = createActivity(1L, person, "Research project");

        when(personRepository.findById(10L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(1L)).thenReturn(Optional.of(activity));

        ActivityResponseDTO response = activityService.getActivityById(10L, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Research project", response.getTitle());
    }

    @Test
    void getActivityById_shouldThrowActivityNotFoundExceptionWhenActivityDoesNotExist() {
        when(personRepository.findById(12L)).thenReturn(Optional.of(createPerson(12L)));
        when(activityRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(
                ActivityNotFoundException.class,
                () -> activityService.getActivityById(12L, 2L)
        );
    }

    @Test
    void getActivityById_shouldThrowActivityOwnershipExceptionWhenActivityBelongsToAnotherPerson() {
        Person person = createPerson(10L);
        Activity activity = createActivity(1L, createPerson(20L), "Research project");

        when(personRepository.findById(10L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(1L)).thenReturn(Optional.of(activity));

        assertThrows(
                ActivityOwnershipException.class,
                () -> activityService.getActivityById(10L, 1L)
        );
    }

    @Test
    void getActivitiesByPersonId_shouldReturnActivitiesWhenTheyExist() {
        Person person = createPerson(10L);
        when(personRepository.findById(10L)).thenReturn(Optional.of(person));
        when(activityRepository.findByPersonId(10L)).thenReturn(List.of(
                createActivity(1L, person, "Research project"),
                createActivity(2L, person, "Volunteer work")));

        List<ActivityResponseDTO> responses = activityService.getActivitiesByPersonId(10L);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(List.of("Research project", "Volunteer work"),
                responses.stream().map(ActivityResponseDTO::getTitle).toList());
    }

    @Test
    void getActivitiesByPersonId_shouldReturnEmptyListWhenNoActivitiesExist() {
        when(personRepository.findById(11L)).thenReturn(Optional.of(createPerson(11L)));
        when(activityRepository.findByPersonId(11L)).thenReturn(List.of());

        List<ActivityResponseDTO> responses = activityService.getActivitiesByPersonId(11L);

        assertNotNull(responses);
        assertEquals(List.of(), responses);
    }

    @Test
    void getActivitiesByPersonId_shouldThrowPersonNotFoundExceptionWhenPersonDoesNotExist() {
        when(personRepository.findById(12L)).thenReturn(Optional.empty());

        assertThrows(PersonNotFoundException.class, () -> activityService.getActivitiesByPersonId(12L));

        verify(activityRepository, never()).findByPersonId(12L);
    }

    @Test
    void createActivity_shouldCreateActivityWhenPersonExists() {
        Person person = createPerson(20L);
        ActivityRequestDTO request = createActivityRequest("New activity");
        when(personRepository.findById(20L)).thenReturn(Optional.of(person));
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> {
            Activity savedActivity = invocation.getArgument(0);
            savedActivity.setId(3L);
            return savedActivity;
        });

        ActivityResponseDTO response = activityService.createActivity(20L, request, 20L);

        ArgumentCaptor<Activity> activityCaptor = ArgumentCaptor.forClass(Activity.class);
        verify(activityRepository).save(activityCaptor.capture());
        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertEquals("New activity", response.getTitle());
        assertEquals(person, activityCaptor.getValue().getPerson());
        assertEquals(request.getYear(), activityCaptor.getValue().getYear());
    }

    @Test
    void createActivity_shouldThrowPersonNotFoundExceptionWhenPersonDoesNotExist() {
        when(personRepository.findById(21L)).thenReturn(Optional.empty());

        assertThrows(PersonNotFoundException.class,
                () -> activityService.createActivity(21L, createActivityRequest("Orphan activity"), 21L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldUpdateActivityWhenPersonOwnsIt() {
        Person person = createPerson(30L);
        Activity activity = createActivity(4L, person, "Old title");
        ActivityRequestDTO request = createActivityRequest("Updated title");
        when(personRepository.findById(30L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(4L)).thenReturn(Optional.of(activity));
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivityResponseDTO response = activityService.updateActivity(30L, 4L, request, 30L);

        assertNotNull(response);
        assertEquals(4L, response.getId());
        assertEquals("Updated title", response.getTitle());
        assertEquals(2024, response.getYear());
        assertEquals(person, activity.getPerson());
        verify(activityRepository).save(activity);
    }

    @Test
    void updateActivity_shouldThrowPersonNotFoundExceptionWhenPersonDoesNotExist() {
        when(personRepository.findById(31L)).thenReturn(Optional.empty());

        assertThrows(PersonNotFoundException.class,
                () -> activityService.updateActivity(31L, 5L, createActivityRequest("Updated title"), 31L));

        verify(activityRepository, never()).findById(5L);
        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldThrowActivityNotFoundExceptionWhenActivityDoesNotExist() {
        when(personRepository.findById(32L)).thenReturn(Optional.of(createPerson(32L)));
        when(activityRepository.findById(6L)).thenReturn(Optional.empty());

        assertThrows(ActivityNotFoundException.class,
                () -> activityService.updateActivity(32L, 6L, createActivityRequest("Updated title"), 32L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldThrowActivityOwnershipExceptionWhenActivityBelongsToAnotherPerson() {
        when(personRepository.findById(33L)).thenReturn(Optional.of(createPerson(33L)));
        when(activityRepository.findById(7L)).thenReturn(Optional.of(
                createActivity(7L, createPerson(34L), "Another person's activity")));

        assertThrows(ActivityOwnershipException.class,
                () -> activityService.updateActivity(33L, 7L, createActivityRequest("Updated title"), 33L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void deleteActivity_shouldDeleteActivityWhenPersonOwnsIt() {
        Activity activity = createActivity(8L, createPerson(40L), "Activity to delete");
        when(personRepository.findById(40L)).thenReturn(Optional.of(activity.getPerson()));
        when(activityRepository.findById(8L)).thenReturn(Optional.of(activity));

        activityService.deleteActivity(40L, 8L, 40L);

        verify(activityRepository).delete(activity);
    }

    @Test
    void deleteActivity_shouldThrowPersonNotFoundExceptionWhenPersonDoesNotExist() {
        when(personRepository.findById(41L)).thenReturn(Optional.empty());

        assertThrows(PersonNotFoundException.class, () -> activityService.deleteActivity(41L, 9L, 41L));

        verify(activityRepository, never()).findById(9L);
        verify(activityRepository, never()).delete(any(Activity.class));
    }

    @Test
    void deleteActivity_shouldThrowActivityNotFoundExceptionWhenActivityDoesNotExist() {
        when(personRepository.findById(42L)).thenReturn(Optional.of(createPerson(42L)));
        when(activityRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ActivityNotFoundException.class, () -> activityService.deleteActivity(42L, 10L, 42L));

        verify(activityRepository, never()).delete(any(Activity.class));
    }

    @Test
    void deleteActivity_shouldThrowActivityOwnershipExceptionWhenActivityBelongsToAnotherPerson() {
        when(personRepository.findById(43L)).thenReturn(Optional.of(createPerson(43L)));
        when(activityRepository.findById(11L)).thenReturn(Optional.of(
                createActivity(11L, createPerson(44L), "Another person's activity")));

        assertThrows(ActivityOwnershipException.class, () -> activityService.deleteActivity(43L, 11L, 43L));

        verify(activityRepository, never()).delete(any(Activity.class));
    }

    @Test
    void createActivity_shouldThrowForbiddenWhenCvBelongsToAnotherPerson() {
        assertThrows(ForbiddenOperationException.class,
                () -> activityService.createActivity(50L, createActivityRequest("Intrusion"), 51L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldThrowForbiddenWhenCvBelongsToAnotherPerson() {
        assertThrows(ForbiddenOperationException.class,
                () -> activityService.updateActivity(50L, 12L, createActivityRequest("Intrusion"), 51L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void deleteActivity_shouldThrowForbiddenWhenCvBelongsToAnotherPerson() {
        assertThrows(ForbiddenOperationException.class,
                () -> activityService.deleteActivity(50L, 12L, 51L));

        verify(activityRepository, never()).delete(any(Activity.class));
    }

    @Test
    void createActivity_shouldThrowDuplicateWhenSameActivityExists() {
        when(personRepository.findById(60L)).thenReturn(Optional.of(createPerson(60L)));
        when(activityRepository.existsByPersonIdAndYearAndNatureAndTitleIgnoreCase(
                60L, 2024, Nature.AUTRE, "Duplicate")).thenReturn(true);

        assertThrows(DuplicateActivityException.class,
                () -> activityService.createActivity(60L, createActivityRequest(" Duplicate "), 60L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldThrowDuplicateWhenAnotherActivityHasSameValues() {
        Person person = createPerson(61L);
        when(personRepository.findById(61L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(13L)).thenReturn(Optional.of(createActivity(13L, person, "Old title")));
        when(activityRepository.existsByPersonIdAndYearAndNatureAndTitleIgnoreCaseAndIdNot(
                61L, 2024, Nature.AUTRE, "Duplicate", 13L)).thenReturn(true);

        assertThrows(DuplicateActivityException.class,
                () -> activityService.updateActivity(61L, 13L, createActivityRequest("Duplicate"), 61L));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_shouldAllowSavingActivityWithoutChangingTitle() {
        Person person = createPerson(62L);
        Activity activity = createActivity(14L, person, "Same title");
        when(personRepository.findById(62L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(14L)).thenReturn(Optional.of(activity));
        when(activityRepository.existsByPersonIdAndYearAndNatureAndTitleIgnoreCaseAndIdNot(
                62L, 2024, Nature.AUTRE, "Same title", 14L)).thenReturn(false);
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivityResponseDTO response = activityService.updateActivity(62L, 14L, createActivityRequest("Same title"), 62L);

        assertEquals("Same title", response.getTitle());
        verify(activityRepository).save(activity);
    }

    @Test
    void createActivity_acceptsCurrentYear() {
        Person person = createPerson(70L);
        ActivityRequestDTO request = createActivityRequest("This year");
        request.setYear(Year.now().getValue());
        when(personRepository.findById(70L)).thenReturn(Optional.of(person));
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivityResponseDTO response = activityService.createActivity(70L, request, 70L);

        assertEquals(Year.now().getValue(), response.getYear());
    }

    @Test
    void createActivity_rejectsNextYear() {
        ActivityRequestDTO request = createActivityRequest("Next year");
        request.setYear(Year.now().getValue() + 1);

        InvalidFieldException exception = assertThrows(InvalidFieldException.class,
                () -> activityService.createActivity(71L, request, 71L));

        assertEquals("year", exception.getField());
        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void updateActivity_acceptsCurrentYear() {
        Person person = createPerson(72L);
        Activity activity = createActivity(15L, person, "Old title");
        ActivityRequestDTO request = createActivityRequest("This year");
        request.setYear(Year.now().getValue());
        when(personRepository.findById(72L)).thenReturn(Optional.of(person));
        when(activityRepository.findById(15L)).thenReturn(Optional.of(activity));
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivityResponseDTO response = activityService.updateActivity(72L, 15L, request, 72L);

        assertEquals(Year.now().getValue(), response.getYear());
    }

    @Test
    void updateActivity_rejectsNextYear() {
        ActivityRequestDTO request = createActivityRequest("Next year");
        request.setYear(Year.now().getValue() + 1);

        InvalidFieldException exception = assertThrows(InvalidFieldException.class,
                () -> activityService.updateActivity(73L, 16L, request, 73L));

        assertEquals("year", exception.getField());
        verify(activityRepository, never()).save(any(Activity.class));
    }

    private ActivityRequestDTO createActivityRequest(String title) {
        ActivityRequestDTO request = new ActivityRequestDTO();
        request.setYear(2024);
        request.setNature(Nature.AUTRE);
        request.setTitle(title);
        request.setDescription("Activity description");
        request.setWebsite("https://example.com");
        return request;
    }

    private Activity createActivity(Long id, Person person, String title) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setYear(2023);
        activity.setNature(Nature.EXPERIENCE);
        activity.setTitle(title);
        activity.setDescription("Activity description");
        activity.setWebsite("https://example.com");
        activity.setPerson(person);
        return activity;
    }

    private Person createPerson(Long id) {
        Person person = new Person();
        person.setId(id);
        return person;
    }
}
