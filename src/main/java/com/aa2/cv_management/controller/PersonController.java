package com.aa2.cv_management.controller;

import com.aa2.cv_management.dto.person.PersonRequestDTO;
import com.aa2.cv_management.dto.person.PersonResponseDTO;
import com.aa2.cv_management.service.PersonService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {

    private static final int MAX_PAGE_SIZE = 100;

    private final PersonService personService;

    @GetMapping
    public PagedModel<PersonResponseDTO> getPersons(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("lastName", "firstName"));
        Page<PersonResponseDTO> result = personService.searchPersons(q, pageable);
        return new PagedModel<>(result);
    }

    @GetMapping("/{id}")
    public PersonResponseDTO getPerson(@PathVariable Long id) {
        return personService.getPersonById(id);
    }

    @PostMapping
    public ResponseEntity<PersonResponseDTO> createPerson(@Valid @RequestBody PersonRequestDTO request,
                                                          @AuthenticationPrincipal Jwt jwt) {
        PersonResponseDTO created = personService.createPerson(request, currentPersonId(jwt));
        return ResponseEntity.created(URI.create("/api/persons/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public PersonResponseDTO updatePerson(@PathVariable Long id,
                                          @Valid @RequestBody PersonRequestDTO request,
                                          @AuthenticationPrincipal Jwt jwt) {
        return personService.updatePerson(id, request, currentPersonId(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        personService.deletePerson(id, currentPersonId(jwt));
        return ResponseEntity.noContent().build();
    }

    private Long currentPersonId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
