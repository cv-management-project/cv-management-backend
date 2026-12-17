package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.dto.person.PersonResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.AccountNotFoundException;
import com.aa2.cv_management.exception.EmailAlreadyUsedException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.repository.PersonRepository;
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
    private PasswordEncoder passwordEncoder;

    private PersonService personService;

    private ModelMapper modelMapper;

    @BeforeEach
    void setUp() {
        modelMapper = new ModelMapper();
        personService = new PersonService(personRepository, modelMapper, passwordEncoder);
    }

    @Test
    void createPerson_savesPersonWithEncodedPassword() {
        PersonRequestDTO request = createRequest("create@example.com", "plain-password");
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
        assertEquals(1L, response.getId());
        assertEquals("create@example.com", response.getEmail());
    }

    @Test
    void createPerson_throwsWhenEmailIsAlreadyUsed() {
        PersonRequestDTO request = createRequest("duplicate@example.com", "plain-password");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);
        when(personRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> personService.createPerson(request, CREATOR_ID));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenCreatorAccountWasDeleted() {
        PersonRequestDTO request = createRequest("new@example.com", "plain-password");
        when(personRepository.existsById(CREATOR_ID)).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () -> personService.createPerson(request, CREATOR_ID));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenPasswordIsMissing() {
        PersonRequestDTO request = createRequest("missing-password@example.com", null);
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);

        InvalidFieldException exception =
                assertThrows(InvalidFieldException.class, () -> personService.createPerson(request, CREATOR_ID));

        assertEquals("password", exception.getField());
        verify(personRepository, never()).existsByEmail(any(String.class));
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void createPerson_throwsWhenPasswordIsBlank() {
        PersonRequestDTO request = createRequest("blank-password@example.com", "   ");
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

    @Test
    void updatePerson_rejectsNewPasswordOf73Bytes() {
        PersonRequestDTO request = createRequest("update@example.com", "é".repeat(36) + "a");

        InvalidFieldException exception =
                assertThrows(InvalidFieldException.class, () -> personService.updatePerson(19L, request, 19L));

        assertEquals("password", exception.getField());
        verify(personRepository, never()).save(any(Person.class));
    }

    private void assertPasswordAcceptedAtCreation(String password) {
        PersonRequestDTO request = createRequest("valid-" + password.length() + "@example.com", password);
        when(personRepository.existsById(CREATOR_ID)).thenReturn(true);
        when(personRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        personService.createPerson(request, CREATOR_ID);

        verify(passwordEncoder).encode(password);
    }

    private void assertPasswordRejectedAtCreation(String password) {
        PersonRequestDTO request = createRequest("too-long@example.com", password);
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
    void getAllPersons_returnsMappedPeople() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(
                createPerson(11L, "first@example.com"),
                createPerson(12L, "second@example.com")), pageable, 2));

        Page<PersonResponseDTO> responses = personService.getAllPersons(pageable);

        assertEquals(2, responses.getTotalElements());
        assertEquals(List.of("first@example.com", "second@example.com"),
                responses.getContent().stream().map(PersonResponseDTO::getEmail).toList());
    }

    @Test
    void searchPersons_delegatesToRepositorySearch() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.search("dup", pageable)).thenReturn(new PageImpl<>(List.of(
                createPerson(20L, "dupont@example.com")), pageable, 1));

        Page<PersonResponseDTO> responses = personService.searchPersons("  dup ", pageable);

        assertEquals(1, responses.getTotalElements());
        assertEquals("dupont@example.com", responses.getContent().get(0).getEmail());
    }

    @Test
    void searchPersons_returnsAllWhenQueryIsBlank() {
        Pageable pageable = PageRequest.of(0, 20);
        when(personRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        personService.searchPersons("  ", pageable);

        verify(personRepository).findAll(pageable);
        verify(personRepository, never()).search(any(String.class), any(Pageable.class));
    }

    @Test
    void updatePerson_updatesPersonAndEncodesNewPassword() {
        Person person = createPerson(13L, "before@example.com");
        PersonRequestDTO request = createRequest("after@example.com", "new-password");
        request.setFirstName("Updated");
        when(personRepository.findById(13L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("after@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new-password");
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PersonResponseDTO response = personService.updatePerson(13L, request, 13L);

        assertEquals("after@example.com", response.getEmail());
        assertEquals("Updated", response.getFirstName());
        assertEquals("encoded-new-password", person.getPassword());
        verify(personRepository).save(person);
    }

    @Test
    void updatePerson_throwsWhenEmailBelongsToAnotherPerson() {
        Person person = createPerson(14L, "current@example.com");
        Person otherPerson = createPerson(15L, "taken@example.com");
        PersonRequestDTO request = createRequest("taken@example.com", "new-password");
        when(personRepository.findById(14L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(otherPerson));

        assertThrows(EmailAlreadyUsedException.class, () -> personService.updatePerson(14L, request, 14L));

        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void updatePerson_preservesPasswordWhenNoNewPasswordIsProvided() {
        Person person = createPerson(16L, "preserve@example.com");
        person.setPassword("existing-encoded-password");
        PersonRequestDTO request = createRequest("preserve@example.com", null);
        when(personRepository.findById(16L)).thenReturn(Optional.of(person));
        when(personRepository.findByEmail("preserve@example.com")).thenReturn(Optional.of(person));
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> invocation.getArgument(0));

        personService.updatePerson(16L, request, 16L);

        assertEquals("existing-encoded-password", person.getPassword());
        verify(passwordEncoder, never()).encode(any(String.class));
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
        PersonRequestDTO request = createRequest("other@example.com", "new-password");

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
                () -> personService.updatePerson(18L, createRequest("missing@example.com", "password"), 18L));
        assertThrows(PersonNotFoundException.class, () -> personService.deletePerson(18L, 18L));

        verify(personRepository, never()).save(any(Person.class));
        verify(personRepository, never()).delete(any(Person.class));
    }

    private PersonRequestDTO createRequest(String email, String password) {
        PersonRequestDTO request = new PersonRequestDTO();
        request.setLastName("Doe");
        request.setFirstName("Jane");
        request.setEmail(email);
        request.setBirthDate(LocalDate.of(1990, 1, 1));
        request.setPassword(password);
        return request;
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
