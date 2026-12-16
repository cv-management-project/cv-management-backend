package com.aa2.cv_management.service;

import com.aa2.cv_management.dto.ValidationRules;
import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.dto.person.PersonResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.AccountNotFoundException;
import com.aa2.cv_management.exception.EmailAlreadyUsedException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.exception.PersonNotFoundException;
import com.aa2.cv_management.repository.PersonRepository;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonService {

    private final PersonRepository personRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public PersonResponseDTO createPerson(PersonRequestDTO request, Long currentPersonId) {
        if (!personRepository.existsById(currentPersonId)) {
            throw new AccountNotFoundException();
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new InvalidFieldException("password", "Le mot de passe est obligatoire.");
        }
        checkPasswordLength(request.getPassword());
        if (personRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyUsedException(request.getEmail());
        }

        Person person = modelMapper.map(request, Person.class);
        person.setPassword(passwordEncoder.encode(request.getPassword()));

        Person savedPerson = personRepository.save(person);
        return toResponse(savedPerson);
    }

    public PersonResponseDTO getPersonById(Long id) {
        return toResponse(findPersonById(id));
    }

    public Page<PersonResponseDTO> getAllPersons(Pageable pageable) {
        return personRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<PersonResponseDTO> searchPersons(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return getAllPersons(pageable);
        }
        return personRepository.search(query.trim(), pageable).map(this::toResponse);
    }

    @Transactional
    public PersonResponseDTO updatePerson(Long id, PersonRequestDTO request, Long currentPersonId) {
        checkOwnership(id, currentPersonId);
        String newPassword = request.getPassword();
        boolean passwordChanged = newPassword != null && !newPassword.isBlank();
        if (passwordChanged) {
            checkPasswordLength(newPassword);
        }
        Person person = findPersonById(id);
        personRepository.findByEmail(request.getEmail())
                .filter(existingPerson -> !existingPerson.getId().equals(person.getId()))
                .ifPresent(existingPerson -> {
                    throw new EmailAlreadyUsedException(request.getEmail());
                });

        String currentPassword = person.getPassword();
        modelMapper.map(request, person);
        person.setPassword(passwordChanged ? passwordEncoder.encode(newPassword) : currentPassword);

        Person updatedPerson = personRepository.save(person);
        return toResponse(updatedPerson);
    }

    @Transactional
    public void deletePerson(Long id, Long currentPersonId) {
        checkOwnership(id, currentPersonId);
        Person person = findPersonById(id);
        personRepository.delete(person);
    }

    private void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > ValidationRules.PASSWORD_MAX_BYTES) {
            throw new InvalidFieldException("password",
                    "Le mot de passe est trop long (72 octets maximum, un caractère accentué compte pour 2).");
        }
    }

    private void checkOwnership(Long personId, Long currentPersonId) {
        if (!personId.equals(currentPersonId)) {
            throw new ForbiddenOperationException("You can only modify your own profile.");
        }
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException("Person not found with id: " + id));
    }

    private PersonResponseDTO toResponse(Person person) {
        return modelMapper.map(person, PersonResponseDTO.class);
    }
}
