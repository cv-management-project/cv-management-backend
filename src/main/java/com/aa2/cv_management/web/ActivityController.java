package com.aa2.cv_management.web;

import com.aa2.cv_management.config.OpenApiConfig;
import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Activités", description = "Activités qui composent le CV d'une personne")
@RestController
@RequestMapping("/api/persons/{personId}/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @Operation(summary = "Lister les activités d'un CV")
    @GetMapping
    public List<ActivityResponseDTO> getActivitiesByPersonId(@PathVariable Long personId) {
        return activityService.getActivitiesByPersonId(personId);
    }

    @Operation(summary = "Consulter une activité")
    @GetMapping("/{activityId}")
    public ActivityResponseDTO getActivityById(@PathVariable Long personId, @PathVariable Long activityId) {
        return activityService.getActivityById(personId, activityId);
    }

    @Operation(summary = "Ajouter une activité à son CV")
    @ApiResponse(responseCode = "201", description = "Activité ajoutée.")
    @ApiResponse(responseCode = "409", description = "Activité identique déjà présente dans le CV.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PostMapping
    public ResponseEntity<ActivityResponseDTO> createActivity(@PathVariable Long personId,
                                                              @Valid @RequestBody ActivityRequestDTO request,
                                                              @AuthenticationPrincipal Jwt jwt) {
        ActivityResponseDTO created = activityService.createActivity(personId, request, currentPersonId(jwt));
        URI location = URI.create("/api/persons/" + personId + "/activities/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Modifier une activité de son CV")
    @ApiResponse(responseCode = "200", description = "Activité modifiée.")
    @ApiResponse(responseCode = "409", description = "Activité identique déjà présente dans le CV.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PutMapping("/{activityId}")
    public ActivityResponseDTO updateActivity(@PathVariable Long personId,
                                              @PathVariable Long activityId,
                                              @Valid @RequestBody ActivityRequestDTO request,
                                              @AuthenticationPrincipal Jwt jwt) {
        return activityService.updateActivity(personId, activityId, request, currentPersonId(jwt));
    }

    @Operation(summary = "Supprimer une activité de son CV")
    @ApiResponse(responseCode = "204", description = "Activité supprimée.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @DeleteMapping("/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long personId,
                                               @PathVariable Long activityId,
                                               @AuthenticationPrincipal Jwt jwt) {
        activityService.deleteActivity(personId, activityId, currentPersonId(jwt));
        return ResponseEntity.noContent().build();
    }

    private Long currentPersonId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
