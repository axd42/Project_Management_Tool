package iscod.project_management_tool.service;

import iscod.project_management_tool.dto.request.CreateProjectRequest;
import iscod.project_management_tool.dto.request.InviteMemberRequest;
import iscod.project_management_tool.dto.response.MemberResponse;
import iscod.project_management_tool.dto.response.ProjectResponse;
import iscod.project_management_tool.exception.ForbiddenException;
import iscod.project_management_tool.exception.ResourceNotFoundException;
import iscod.project_management_tool.model.*;
import iscod.project_management_tool.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectMemberRepository memberRepository;
    @Mock private EmailService emailService;

    @InjectMocks
    private ProjectService projectService;

    private AppUser mockUser;
    private Project mockProject;
    private ProjectMember mockAdminMember;

    @BeforeEach
    void setUp() {
        mockUser = new AppUser("alice", "alice@test.com", "hash");
        mockUser.setId(1L);

        mockProject = new Project("Test Project", "desc", LocalDate.of(2025, 1, 1));
        mockProject.setId(1L);

        mockAdminMember = new ProjectMember(mockProject, mockUser, Role.ADMIN);
    }

    @Test
    void createProject_shouldSaveProjectAndAddCreatorAsAdmin() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(projectRepository.save(any(Project.class))).thenReturn(mockProject);
        when(memberRepository.save(any(ProjectMember.class))).thenReturn(mockAdminMember);

        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("Test Project");
        request.setDescription("desc");
        request.setStartingDate("2025-01-01");
        request.setCreatedByUserId(1L);

        ProjectResponse response = projectService.createProject(request);

        assertNotNull(response);
        assertEquals("Test Project", response.getName());
        verify(memberRepository).save(any(ProjectMember.class));
    }

    @Test
    void createProject_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        CreateProjectRequest request = new CreateProjectRequest();
        request.setCreatedByUserId(99L);
        request.setName("Test");
        request.setStartingDate("2025-01-01");

        assertThrows(ResourceNotFoundException.class, () -> projectService.createProject(request));
    }

    @Test
    void getProjectById_shouldReturnProject_whenExists() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));

        ProjectResponse response = projectService.getProjectById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getProjectById_shouldThrow_whenNotFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectById(99L));
    }

    @Test
    void inviteMember_shouldThrow_whenRequesterNotAdmin() {
        AppUser bob = new AppUser("bob", "bob@test.com", "hash");
        bob.setId(2L);
        ProjectMember memberMember = new ProjectMember(mockProject, bob, Role.MEMBER);

        when(memberRepository.findByProjectIdAndUserId(1L, 2L)).thenReturn(Optional.of(memberMember));

        InviteMemberRequest request = new InviteMemberRequest();
        request.setEmail("charlie@test.com");
        request.setRole("MEMBER");
        request.setRequestedByUserId(2L);

        assertThrows(ForbiddenException.class, () -> projectService.inviteMember(1L, request));
    }

    @Test
    void inviteMember_shouldAddMember_whenRequesterIsAdmin() {
        AppUser charlie = new AppUser("charlie", "charlie@test.com", "hash");
        charlie.setId(3L);

        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        when(userRepository.findByEmail("charlie@test.com")).thenReturn(Optional.of(charlie));
        when(memberRepository.existsByProjectIdAndUserId(1L, 3L)).thenReturn(false);
        when(memberRepository.save(any())).thenReturn(new ProjectMember(mockProject, charlie, Role.MEMBER));
        doNothing().when(emailService).sendInvitation(any(), any(), any(), any());

        InviteMemberRequest request = new InviteMemberRequest();
        request.setEmail("charlie@test.com");
        request.setRole("MEMBER");
        request.setRequestedByUserId(1L);

        MemberResponse response = projectService.inviteMember(1L, request);

        assertNotNull(response);
        assertEquals("charlie", response.getUsername());
    }

    @Test
    void getMembers_shouldReturnMemberList() {
        when(memberRepository.findByProjectId(1L)).thenReturn(List.of(mockAdminMember));

        List<MemberResponse> members = projectService.getMembers(1L);

        assertEquals(1, members.size());
        assertEquals("ADMIN", members.get(0).getRole());
    }

    @Test
    void getAllProjects_shouldReturnAll() {
        when(projectRepository.findAll()).thenReturn(List.of(mockProject));

        List<ProjectResponse> projects = projectService.getAllProjects();

        assertEquals(1, projects.size());
    }
}
