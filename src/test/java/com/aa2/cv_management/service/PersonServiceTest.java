package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.aa2.cv_management.dao.ActivityMatch;
import com.aa2.cv_management.dao.ActivityRepository;
import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.AccountNotFoundException;
import com.aa2.cv_management.exception.EmailAlreadyUsedException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.model.dto.person.PersonCreateRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonResponseDTO;
import com.aa2.cv_management.model.dto.person.PersonSearchResultDTO;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.model.enums.Nature;
import com.aa2.cv_management.model.enums.SearchField;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    private static final Long CREATOR_ID = 99L;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private PersonService personService;

    private ModelMapper modelMapper;

    @BeforeEach
    void setUp() {
        modelMapper = new ModelMapper();
        personService = new PersonService(personRepository, activityRepository, modelMapper, passwordEncoder);
    }

    @Test
    void createPerson_savesPersonWithEncodedProvisionalPassword() {
        PersonCreateRequestDTO request = createRequest("create@example.com", "plain-password");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);
        when(personRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> {
            Person person = invocation.getArgument(0);
            person.setId(1L);
            return person;
        });

        PersonResponseDTO response = personService.createPerson(request, CREATOR_ID);

        ArgumentCaptor<Person> personCaptor = ArgumentCaptor.forClass(Person.class);
        verify(personRepository).save(personCaptor.capture());
        assertEquals("encoded-password", personCaptor.getValue().getPassword());
        assertTrue(personCaptor.getValue().isMustChangePassword());
        assertEquals(1L, response.getId());
        assertEquals("create@example.com", response.getEmail());
    }

    @Test
    void createPerson_throwsWhenEmailIsAlreadyUsed() {
        PersonCreateRequestDTO request = createRequest("duplicate@example.com", "plain-password");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);
        when(personRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> personService.createPerson(request, CREATOR_ID));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenCreatorAccountWasDeleted() {
        PersonCreateRequestDTO request = createRequest("new@example.com", "plain-password");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () -> personService.createPerson(request, CREATOR_ID));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenPasswordIsMissing() {
        PersonCreateRequestDTO request = createRequest("missing-password@example.com", null);
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);

        InvalidFieldException exception =
                assertThrows(InvalidFieldException.class, () -> personService.createPerson(request, CREATOR_ID));

        assertEquals("password", exception.getField());
        verify(personRepository, never()).existsByEmail(any(String.class));
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenPasswordIsBlank() {
        PersonCreateRequestDTO request = createRequest("blank-password@example.com", "   ");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);

        assertThrows(InvalidFieldException.class, () -> personService.createPerson(request, CREATOR_ID));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_acceptsPasswordOf72Bytes() {
        assertPasswordAcceptedAtCreation("a".repeat(72));
        assertPasswordAcceptedAtCreation("é".repeat(36));
    }

    @Test
    void createPerson_rejectsPasswordOf73Bytes() {
        assertPasswordRejectedAtCreation("a".repeat(73));
        assertPasswordRejectedAtCreation("é".repeat(36) + "a");
    }

    private void assertPasswordAcceptedAtCreation(String password) {
        PersonCreateRequestDTO request = createRequest("valid-" + password.length() + "@example.com", password);
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);
        when(personRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        personService.createPerson(request, CREATOR_ID);

        verify(passwordEncoder).encode(password);
    }

    private void assertPasswordRejectedAtCreation(String password) {
        PersonCreateRequestDTO request = createRequest("too-long@example.com", password);
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);

        InvalidFieldException exception =
                assertThrows(InvalidFieldException.class, () -> personService.createPerson(request, CREATOR_ID));

        assertEquals("password", exception.getField());
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void getPersonById_returnsPersonResponse() {
        Person person = createPerson(10L, "get@example.com");
        when(personRepository.findById(10L)).thenReturn(Optional.of(person));

        PersonResponseDTO response = personService.getPersonById(10L);

        assertEquals(10L, response.getId());
        assertEquals("get@example.com", response.getEmail());
    }

    @Test
    void searchPersons_withoutQuery_listsEveryoneWithoutReadingActivities() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(
                createPerson(11L, "first@example.com"),
                createPerson(12L, "second@example.com")), pageable, 2));

        for (SearchField field : SearchField.values()) {
            Page<PersonSearchResultDTO> responses = personService.searchPersons("  ", field, pageable);

            assertEquals(List.of("first@example.com", "second@example.com"),
                    responses.getContent().stream().map(PersonSearchResultDTO::getEmail).toList());
            assertNull(responses.getContent().get(0).getMatchedActivity());
        }
        verify(personRepository, never()).search(any(String.class), any(Pageable.class));
        verifyNoInteractions(activityRepository);
    }

    @Test
    void searchPersons_usesTheQueryOfTheSelectedField() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Person> empty = Page.empty(pageable);
        when(personRepository.search("dup", pageable)).thenReturn(empty);
        when(personRepository.searchByName("dup", pageable)).thenReturn(empty);
        when(personRepository.searchByActivityTitle("dup", pageable)).thenReturn(empty);

        personService.searchPersons("  dup ", SearchField.ALL, pageable);
        personService.searchPersons("  dup ", SearchField.NAME, pageable);
        personService.searchPersons("  dup ", SearchField.ACTIVITY, pageable);

        verify(personRepository).search("dup", pageable);
        verify(personRepository).searchByName("dup", pageable);
        verify(personRepository).searchByActivityTitle("dup", pageable);
        verifyNoInteractions(activityRepository);
    }

    @Test
    void searchPersons_byName_neverReadsActivities() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.searchByName("dup", pageable)).thenReturn(new PageImpl<>(List.of(
                createPerson(20L, "dupont@example.com")), pageable, 1));

        Page<PersonSearchResultDTO> responses = personService.searchPersons("dup", SearchField.NAME, pageable);

        assertEquals("dupont@example.com", responses.getContent().get(0).getEmail());
        assertNull(responses.getContent().get(0).getMatchedActivity());
        verifyNoInteractions(activityRepository);
    }

    @Test
    void searchPersons_keepsTheMostRecentMatchAndCountsTheOthers() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.search("java", pageable)).thenReturn(new PageImpl<>(List.of(
                createPerson(20L, "dev@example.com"),
                createPerson(21L, "name@example.com")), pageable, 2));
        when(activityRepository.findTitleMatches(List.of(20L, 21L), "java")).thenReturn(List.of(
                new ActivityMatch(20L, "Développeur Java", Nature.EXPERIENCE, 2025),
                new ActivityMatch(20L, "Stage Java", Nature.EXPERIENCE, 2022),
                new ActivityMatch(20L, "Formation Java", Nature.FORMATION, 2020)));

        List<PersonSearchResultDTO> responses = personService
                .searchPersons("java", SearchField.ALL, pageable).getContent();

        assertEquals("Développeur Java", responses.get(0).getMatchedActivity().title());
        assertEquals(Nature.EXPERIENCE, responses.get(0).getMatchedActivity().nature());
        assertEquals(2025, responses.get(0).getMatchedActivity().year());
        assertEquals(2, responses.get(0).getOtherMatchedActivities());
        assertNull(responses.get(1).getMatchedActivity());
        assertEquals(0, responses.get(1).getOtherMatchedActivities());
    }

    @Test
    void searchPersons_withEmptyPage_doesNotReadActivities() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.searchByActivityTitle("absent", pageable)).thenReturn(Page.empty(pageable));

        personService.searchPersons("absent", SearchField.ACTIVITY, pageable);

        verifyNoInteractions(activityRepository);
    }

    @Test
    void searchPersons_escapesLikeWildcards() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.searchByName("100\\%\\_a\\\\b", pageable)).thenReturn(Page.empty(pageable));

        personService.searchPersons("100%_a\\b", SearchField.NAME, pageable);

        verify(personRepository).searchByName("100\\%\\_a\\\\b", pageable);
    }

    @Test
    void updatePerson_updatesProfileWithoutChangingPassword() {
        Person person = createPerson(13L, "before@example.com");
        person.setMustChangePassword(false);
        PersonRequestDTO request = updateRequest("after@example.com");
        request.setFirstName("Updated");
        request.setWebsite("https://updated.example.com");
        when(personRepository.findById(13L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("after@example.com")).thenReturn(Optional.empty());
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PersonResponseDTO response = personService.updatePerson(13L, request, 13L);

        assertEquals("after@example.com", response.getEmail());
        assertEquals("Updated", response.getFirstName());
        assertEquals("https://updated.example.com", response.getWebsite());
        assertEquals("encoded-password", person.getPassword());
        assertFalse(person.isMustChangePassword());
        verify(personRepository).save(person);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updatePerson_neverCopiesAPasswordEvenFromACreationRequest() {
        Person person = createPerson(16L, "same@example.com");
        PersonCreateRequestDTO request = createRequest("same@example.com", "plain-password");
        when(personRepository.findById(16L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("same@example.com")).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        personService.updatePerson(16L, request, 16L);

        assertEquals("encoded-password", person.getPassword());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updatePerson_throwsWhenEmailBelongsToAnotherPerson() {
        Person person = createPerson(14L, "current@example.com");
        Person otherPerson = createPerson(15L, "taken@example.com");
        PersonRequestDTO request = updateRequest("taken@example.com");
        when(personRepository.findById(14L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(otherPerson));

        assertThrows(EmailAlreadyUsedException.class, () -> personService.updatePerson(14L, request, 14L));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void deletePerson_deletesExistingPerson() {
        Person person = createPerson(17L, "delete@example.com");
        when(personRepository.findById(17L)).thenReturn(Optional.of(person));

        personService.deletePerson(17L, 17L);

        verify(personRepository).delete(person);
    }

    @Test
    void updatePerson_throwsWhenModifyingAnotherPerson() {
        PersonRequestDTO request = updateRequest("other@example.com");

        assertThrows(ForbiddenOperationException.class, () -> personService.updatePerson(30L, request, 31L));

        verify(personRepository, never()).findById(any(Long.class));
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void deletePerson_throwsWhenDeletingAnotherPerson() {
        assertThrows(ForbiddenOperationException.class, () -> personService.deletePerson(30L, 31L));

        verify(personRepository, never()).delete(any(Person.class));
    }

    @Test
    void serviceOperations_throwWhenPersonDoesNotExist() {
        when(personRepository.findById(18L)).thenReturn(Optional.empty());

        assertThrows(PersonNotFoundException.class, () -> personService.getPersonById(18L));
        assertThrows(PersonNotFoundException.class,
                () -> personService.updatePerson(18L, updateRequest("missing@example.com"), 18L));
        assertThrows(PersonNotFoundException.class, () -> personService.deletePerson(18L, 18L));

        verify(personRepository, never()).save(any(Person.class));
        verify(personRepository, never()).delete(any(Person.class));
    }

    private PersonCreateRequestDTO createRequest(String email, String password) {
        PersonCreateRequestDTO request = new PersonCreateRequestDTO();
        fillProfile(request, email);
        request.setPassword(password);
        return request;
    }

    private PersonRequestDTO updateRequest(String email) {
        PersonRequestDTO request = new PersonRequestDTO();
        fillProfile(request, email);
        return request;
    }

    private void fillProfile(PersonRequestDTO request, String email) {
        request.setLastName("Doe");
        request.setFirstName("Jane");
        request.setEmail(email);
        request.setBirthDate(LocalDate.of(1990, 1, 1));
    }

    private Person createPerson(Long id, String email) {
        Person person = new Person();
        person.setId(id);
        person.setLastName("Doe");
        person.setFirstName("Jane");
        person.setEmail(email);
        person.setBirthDate(LocalDate.of(1990, 1, 1));
        person.setPassword("encoded-password");
        return person;
    }
}
