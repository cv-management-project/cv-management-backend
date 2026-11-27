package com.aa2.cv_management.service;

import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.dto.person.PersonResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public PersonResponseDTO createPerson(PersonRequestDTO request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (personRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("A person with this email already exists.");
        }


        Person person = modelMapper.map(request, Person.class);
        person.setPassword(passwordEncoder.encode(request.getPassword()));

        Person savedPerson = personRepository.save(person);
        return modelMapper.map(savedPerson, PersonResponseDTO.class);
    }

    public PersonResponseDTO getPersonById(Long id) {
        Person person = findPersonById(id);
        return modelMapper.map(person, PersonResponseDTO.class);
    }

    public List<PersonResponseDTO> getAllPersons() {
        return personRepository.findAll().stream()
                .map(person -> modelMapper.map(person, PersonResponseDTO.class))
                .toList();
    }

    public PersonResponseDTO updatePerson(Long id, PersonRequestDTO request) {
        Person person = findPersonById(id);
        personRepository.findByEmail(request.getEmail())
                .filter(existingPerson -> !existingPerson.getId().equals(person.getId()))
                .ifPresent(existingPerson -> {
                    throw new IllegalArgumentException("A person with this email already exists.");
                });

        String currentPassword = person.getPassword();
        modelMapper.map(request, person);
        String newPassword = request.getPassword();
        person.setPassword(newPassword == null || newPassword.isBlank()
                ? currentPassword
                : passwordEncoder.encode(newPassword));

        Person updatedPerson = personRepository.save(person);
        return modelMapper.map(updatedPerson, PersonResponseDTO.class);
    }

    public void deletePerson(Long id) {
        Person person = findPersonById(id);
        personRepository.delete(person);
    }

    private Person findPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person not found with id: " + id));
    }
}
