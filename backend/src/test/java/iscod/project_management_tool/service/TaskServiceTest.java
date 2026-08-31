package iscod.project_management_tool.service;

import iscod.project_management_tool.dto.request.CreateTaskRequest;
import iscod.project_management_tool.dto.request.UpdateTaskRequest;
import iscod.project_management_tool.dto.response.TaskResponse;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectMemberRepository memberRepository;
    @Mock private TaskHistoryRepository historyRepository;
    @Mock private EmailService emailService;

    @InjectMocks
    private TaskService taskService;

    private AppUser mockUser;
    private Project mockProject;
    private Task mockTask;
    private ProjectMember mockAdminMember;

    @BeforeEach
    void setUp() {
        mockUser = new AppUser("alice", "alice@test.com", "hash");
        mockUser.setId(1L);

        mockProject = new Project("Test", "desc", LocalDate.of(2025, 1, 1));
        mockProject.setId(1L);

        mockTask = new Task();
        mockTask.setId(1L);
        mockTask.setName("Task 1");
        mockTask.setDescription("desc");
        mockTask.setStatus(TaskStatus.TODO);
        mockTask.setPriority(Priority.MEDIUM);
        mockTask.setProject(mockProject);
        mockTask.setAssignedUsers(new ArrayList<>());

        mockAdminMember = new ProjectMember(mockProject, mockUser, Role.ADMIN);
    }

    @Test
    void createTask_shouldSaveTask_whenUserIsAdmin() {
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        CreateTaskRequest request = new CreateTaskRequest();
        request.setName("Task 1");
        request.setProjectId(1L);
        request.setCreatedByUserId(1L);
        request.setPriority("MEDIUM");

        TaskResponse response = taskService.createTask(request);

        assertNotNull(response);
        assertEquals("Task 1", response.getName());
    }

    @Test
    void createTask_shouldThrow_whenUserNotMember() {
        when(memberRepository.findByProjectIdAndUserId(1L, 99L)).thenReturn(Optional.empty());

        CreateTaskRequest request = new CreateTaskRequest();
        request.setProjectId(1L);
        request.setCreatedByUserId(99L);

        assertThrows(ForbiddenException.class, () -> taskService.createTask(request));
    }

    @Test
    void updateTask_shouldUpdateStatus_andSaveHistory() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setStatus("IN_PROGRESS");
        request.setUpdatedByUserId(1L);

        TaskResponse response = taskService.updateTask(1L, request);

        assertNotNull(response);
        verify(historyRepository).save(any(TaskHistory.class));
    }

    @Test
    void updateTask_shouldSetCompletionDate_whenStatusIsDone() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setStatus("DONE");
        request.setUpdatedByUserId(1L);

        taskService.updateTask(1L, request);

        assertEquals(TaskStatus.DONE, mockTask.getStatus());
        assertNotNull(mockTask.getCompletionDate());
    }

    @Test
    void updateTask_shouldThrow_whenTaskNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setUpdatedByUserId(1L);

        assertThrows(ResourceNotFoundException.class, () -> taskService.updateTask(99L, request));
    }

    @Test
    void getTasksByProject_shouldReturnList() {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(mockTask));

        List<TaskResponse> tasks = taskService.getTasksByProject(1L);

        assertEquals(1, tasks.size());
        assertEquals("Task 1", tasks.get(0).getName());
    }

    @Test
    void getTaskById_shouldReturnTask_whenExists() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));

        TaskResponse response = taskService.getTaskById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getTaskById_shouldThrow_whenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void updateTask_shouldNotifyNewAssignees() {
        AppUser bob = new AppUser("bob", "bob@test.com", "hash");
        bob.setId(2L);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(userRepository.findById(2L)).thenReturn(Optional.of(bob));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);
        doNothing().when(emailService).sendTaskAssignment(any(), any(), any(), any());

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setAssignedToIds(List.of(2L));
        request.setUpdatedByUserId(1L);

        taskService.updateTask(1L, request);

        verify(emailService).sendTaskAssignment(
            eq("bob@test.com"), eq("bob"), any(), any()
        );
    }
    
    @Test
    void createTask_withDeadline_shouldParseDate() {
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);
 
        CreateTaskRequest request = new CreateTaskRequest();
        request.setName("Task with deadline");
        request.setProjectId(1L);
        request.setCreatedByUserId(1L);
        request.setPriority("HIGH");
        request.setDeadline("2025-12-31"); // branche deadline non null
 
        TaskResponse response = taskService.createTask(request);
        assertNotNull(response);
    }
 
    @Test
    void createTask_withNullPriority_shouldDefaultToMedium() {
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);
 
        CreateTaskRequest request = new CreateTaskRequest();
        request.setName("Task");
        request.setProjectId(1L);
        request.setCreatedByUserId(1L);
        request.setPriority(null); // branche priority null
 
        taskService.createTask(request);
        verify(taskRepository).save(any(Task.class));
    }
 
    @Test
    void updateTask_withNameChange_shouldSaveHistory() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setName("New Name"); // branche name changé
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withSameName_shouldNotSaveHistory() {
        mockTask.setName("Task 1");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setName("Task 1"); // branche name identique
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository, never()).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withPriorityChange_shouldSaveHistory() {
        mockTask.setPriority(Priority.LOW);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setPriority("HIGH"); // branche priority changée
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withSamePriority_shouldNotSaveHistory() {
        mockTask.setPriority(Priority.MEDIUM);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setPriority("MEDIUM"); // branche priority identique
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository, never()).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withDeadline_shouldSaveHistory() {
        mockTask.setDeadline(LocalDate.of(2025, 1, 1));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setDeadline("2025-12-31"); // branche deadline non null
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withNullDeadline_shouldNotSaveHistoryForDeadline() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setDeadline(null); // branche deadline null
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository, never()).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_withDescriptionChange_shouldSaveHistory() {
        mockTask.setDescription("old desc");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setDescription("new desc"); // branche description changée
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        verify(historyRepository).save(any(TaskHistory.class));
    }
 
    @Test
    void updateTask_statusInProgress_shouldNotSetCompletionDate() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));
        when(memberRepository.findByProjectIdAndUserId(1L, 1L)).thenReturn(Optional.of(mockAdminMember));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any())).thenReturn(mockTask);
 
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setStatus("IN_PROGRESS"); // branche status != DONE
        request.setUpdatedByUserId(1L);
 
        taskService.updateTask(1L, request);
        assertNull(mockTask.getCompletionDate());
    }
 
    @Test
    void getTaskHistory_shouldReturnList() {
        TaskHistory history = new TaskHistory(mockTask, mockUser, "status", "TODO", "DONE");
        when(historyRepository.findByTaskIdOrderByChangedAtDesc(1L)).thenReturn(List.of(history));
 
        var result = taskService.getTaskHistory(1L);
        assertEquals(1, result.size());
        assertEquals("status", result.get(0).getFieldName());
    }
}
