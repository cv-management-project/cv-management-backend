package com.aa2.cv_management.service;

import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.dto.person.PersonResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.EmailAlreadyUsedException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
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
    public PersonResponseDTO createPerson(PersonRequestDTO request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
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
        Person person = findPersonById(id);
        personRepository.findByEmail(request.getEmail())
                .filter(existingPerson -> !existingPerson.getId().equals(person.getId()))
                .ifPresent(existingPerson -> {
                    throw new EmailAlreadyUsedException(request.getEmail());
                });

        String currentPassword = person.getPassword();
        modelMapper.map(request, person);
        String newPassword = request.getPassword();
        person.setPassword(newPassword == null || newPassword.isBlank()
                ? currentPassword
                : passwordEncoder.encode(newPassword));

        Person updatedPerson = personRepository.save(person);
        return toResponse(updatedPerson);
    }

    @Transactional
    public void deletePerson(Long id, Long currentPersonId) {
        checkOwnership(id, currentPersonId);
        Person person = findPersonById(id);
        personRepository.delete(person);
    }

    private void checkOwnership(Long personId, Long currentPersonId) {
        if (!personId.equals(currentPersonId)) {
            throw new ForbiddenOperationException("You can only modify your own profile.");
        }
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person not found with id: " + id));
    }

    private PersonResponseDTO toResponse(Person person) {
        return modelMapper.map(person, PersonResponseDTO.class);
    }
}
