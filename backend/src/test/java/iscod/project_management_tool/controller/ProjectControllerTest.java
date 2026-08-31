package iscod.project_management_tool.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import iscod.project_management_tool.dto.request.CreateProjectRequest;
import iscod.project_management_tool.dto.response.ProjectResponse;
import iscod.project_management_tool.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProject_shouldReturn201() throws Exception {
        ProjectResponse response = new ProjectResponse(1L, "Test", "desc", LocalDate.of(2025, 1, 1), null);
        when(projectService.createProject(any())).thenReturn(response);

        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("Test");
        request.setDescription("desc");
        request.setStartingDate("2025-01-01");
        request.setCreatedByUserId(1L);

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void getAllProjects_shouldReturn200() throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of(
            new ProjectResponse(1L, "Test", "desc", LocalDate.of(2025, 1, 1), null)
        ));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test"));
    }

    @Test
    void getProjectById_shouldReturn200() throws Exception {
        when(projectService.getProjectById(1L)).thenReturn(
            new ProjectResponse(1L, "Test", "desc", LocalDate.of(2025, 1, 1), null)
        );

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getProjectsByUser_shouldReturn200() throws Exception {
        when(projectService.getProjectsByUser(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/projects/user/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getMembers_shouldReturn200() throws Exception {
        when(projectService.getMembers(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/projects/1/members"))
                .andExpect(status().isOk());
    }
}