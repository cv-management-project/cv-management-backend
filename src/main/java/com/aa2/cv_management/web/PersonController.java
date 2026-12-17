package com.aa2.cv_management.web;

import com.aa2.cv_management.config.OpenApiConfig;
import com.aa2.cv_management.model.dto.person.PersonCreateRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonRequestDTO;
import com.aa2.cv_management.model.dto.person.PersonResponseDTO;
import com.aa2.cv_management.model.dto.person.PersonSearchResultDTO;
import com.aa2.cv_management.model.enums.SearchField;
import com.aa2.cv_management.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Personnes", description = "Annuaire des personnes et gestion de son profil")
@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {

    private static final int MAX_PAGE_SIZE = 100;

    private final PersonService personService;

    @Operation(summary = "Lister ou rechercher des personnes",
            description = "Résultats paginés et triés par nom puis prénom. Lorsqu'une personne est trouvée "
                    + "par un titre d'activité, la plus récente des activités correspondantes est indiquée.")
    @GetMapping
    public PagedModel<PersonSearchResultDTO> getPersons(
            @Parameter(description = "Texte recherché") @RequestParam(required = false) String q,
            @Parameter(description = "Champ recherché : tout, nom ou prénom, titre d'activité")
            @RequestParam(defaultValue = "ALL") SearchField field,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Nombre de résultats par page (100 maximum)")
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("lastName", "firstName", "id"));
        Page<PersonSearchResultDTO> result = personService.searchPersons(q, field, pageable);
        return new PagedModel<>(result);
    }

    @Operation(summary = "Consulter une personne")
    @GetMapping("/{id}")
    public PersonResponseDTO getPerson(@PathVariable Long id) {
        return personService.getPersonById(id);
    }

    @Operation(summary = "Ajouter une personne par cooptation",
            description = "Le mot de passe choisi est provisoire : la personne devra le remplacer à sa première connexion.")
    @ApiResponse(responseCode = "201", description = "Personne ajoutée.")
    @ApiResponse(responseCode = "409", description = "Email déjà utilisé.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PostMapping
    public ResponseEntity<PersonResponseDTO> createPerson(@Valid @RequestBody PersonCreateRequestDTO request,
                                                          @AuthenticationPrincipal Jwt jwt) {
        PersonResponseDTO created = personService.createPerson(request, currentPersonId(jwt));
        return ResponseEntity.created(URI.create("/api/persons/" + created.getId())).body(created);
    }

    @Operation(summary = "Modifier son propre profil",
            description = "Le mot de passe ne peut pas être modifié par cette route.")
    @ApiResponse(responseCode = "200", description = "Profil modifié.")
    @ApiResponse(responseCode = "409", description = "Email déjà utilisé.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PutMapping("/{id}")
    public PersonResponseDTO updatePerson(@PathVariable Long id,
                                          @Valid @RequestBody PersonRequestDTO request,
                                          @AuthenticationPrincipal Jwt jwt) {
        return personService.updatePerson(id, request, currentPersonId(jwt));
    }

    @Operation(summary = "Supprimer son propre compte et son CV")
    @ApiResponse(responseCode = "204", description = "Compte supprimé.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        personService.deletePerson(id, currentPersonId(jwt));
        return ResponseEntity.noContent().build();
    }

    private Long currentPersonId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
