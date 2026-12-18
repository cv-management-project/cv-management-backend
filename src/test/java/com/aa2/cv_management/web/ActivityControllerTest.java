package com.aa2.cv_management.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aa2.cv_management.config.JwtConfig;
import com.aa2.cv_management.config.SecurityConfig;
import com.aa2.cv_management.security.TokenBlacklistService;
import com.aa2.cv_management.model.dto.activity.ActivityRequestDTO;
import com.aa2.cv_management.model.dto.activity.ActivityResponseDTO;
import com.aa2.cv_management.model.enums.Nature;
import com.aa2.cv_management.service.ActivityService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ActivityController.class)
@Import({SecurityConfig.class, JwtConfig.class, TokenBlacklistService.class})
class ActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ActivityService activityService;

    private ActivityResponseDTO createResponseDTO() {
        ActivityResponseDTO response = new ActivityResponseDTO();
        response.setId(1L);
        response.setYear(2025);
        response.setNature(Nature.EXPERIENCE);
        response.setTitle("Développeur Java");
        response.setDescription("Développement backend");
        response.setWebsite("https://example.com");
        return response;
    }

    private ActivityRequestDTO createRequestDTO() {
        ActivityRequestDTO request = new ActivityRequestDTO();
        request.setYear(2025);
        request.setNature(Nature.EXPERIENCE);
        request.setTitle("Développeur Java");
        request.setDescription("Développement backend");
        request.setWebsite("https://example.com");
        return request;
    }

    @Test
    void getActivitiesByPersonIdShouldReturnActivities() throws Exception {
        when(activityService.getActivitiesByPersonId(1L))
                .thenReturn(List.of(createResponseDTO()));

        mockMvc.perform(get("/api/persons/1/activities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Développeur Java"));

        verify(activityService).getActivitiesByPersonId(1L);
    }

    @Test
    void getActivityByIdShouldReturnActivity() throws Exception {
        when(activityService.getActivityById(1L, 2L))
                .thenReturn(createResponseDTO());

        mockMvc.perform(get("/api/persons/1/activities/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Développeur Java"));

        verify(activityService).getActivityById(1L, 2L);
    }

    @Test
    void createActivityShouldReturnCreatedActivity() throws Exception {
        when(activityService.createActivity(eq(1L), any(ActivityRequestDTO.class), eq(1L)))
                .thenReturn(createResponseDTO());

        mockMvc.perform(post("/api/persons/1/activities")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "/api/persons/1/activities/1"))
                .andExpect(jsonPath("$.title").value("Développeur Java"));

        verify(activityService).createActivity(eq(1L), any(ActivityRequestDTO.class), eq(1L));
    }

    @Test
    void updateActivityShouldReturnUpdatedActivity() throws Exception {
        when(activityService.updateActivity(
                eq(1L), eq(2L), any(ActivityRequestDTO.class), eq(1L)))
                .thenReturn(createResponseDTO());

        mockMvc.perform(put("/api/persons/1/activities/2")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDTO())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Développeur Java"));

        verify(activityService).updateActivity(
                eq(1L), eq(2L), any(ActivityRequestDTO.class), eq(1L));
    }

    @Test
    void deleteActivityShouldReturnNoContent() throws Exception {
        doNothing().when(activityService).deleteActivity(1L, 2L, 1L);

        mockMvc.perform(delete("/api/persons/1/activities/2")
                        .with(jwt().jwt(token -> token.subject("1"))))
                .andExpect(status().isNoContent());

        verify(activityService).deleteActivity(1L, 2L, 1L);
    }

    @Test
    void createActivityWithInvalidDataShouldReturnBadRequest() throws Exception {
        ActivityRequestDTO request = createRequestDTO();
        request.setTitle("");

        mockMvc.perform(post("/api/persons/1/activities")
                        .with(jwt().jwt(token -> token.subject("1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(activityService, never())
                .createActivity(any(), any(), any());
    }
}
