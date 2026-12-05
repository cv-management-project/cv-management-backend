package com.aa2.cv_management.controller;

import com.aa2.cv_management.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.service.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/persons/{personId}/activities")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    @GetMapping
    public List<ActivityResponseDTO> getActivitiesByPersonId(@PathVariable Long personId){
        return activityService.getActivitiesByPersonId(personId);
    }

    @GetMapping("/{activityId}")
    public ActivityResponseDTO getActivityById(
            @PathVariable Long personId,
            @PathVariable Long activityId) {
        return activityService.getActivityById(personId, activityId);
    }
    @PostMapping
    public ResponseEntity<ActivityResponseDTO> createActivity(
            @PathVariable Long personId,
            @Valid @RequestBody ActivityRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        ActivityResponseDTO created = activityService.createActivity(personId, request, currentPersonId(jwt));

        URI location = URI.create(
                "/api/persons/" + personId + "/activities/" + created.getId()
        );

        return ResponseEntity.created(location).body(created);
    }
    @PutMapping("/{activityId}")
    public ActivityResponseDTO updateActivity(
            @PathVariable Long personId,
            @PathVariable Long activityId,
            @Valid @RequestBody ActivityRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        return activityService.updateActivity(personId, activityId, request, currentPersonId(jwt));
    }

    @DeleteMapping("/{activityId}")
    public void deleteActivity(
            @PathVariable Long personId,
            @PathVariable Long activityId,
            @AuthenticationPrincipal Jwt jwt) {
        activityService.deleteActivity(personId, activityId, currentPersonId(jwt));
    }

    private Long currentPersonId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

}
