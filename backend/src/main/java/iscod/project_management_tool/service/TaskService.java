package iscod.project_management_tool.service;
 
import iscod.project_management_tool.dto.request.CreateTaskRequest;
import iscod.project_management_tool.dto.request.UpdateTaskRequest;
import iscod.project_management_tool.dto.response.TaskHistoryResponse;
import iscod.project_management_tool.dto.response.TaskResponse;
import iscod.project_management_tool.exception.ForbiddenException;
import iscod.project_management_tool.exception.ResourceNotFoundException;
import iscod.project_management_tool.model.*;
import iscod.project_management_tool.repository.*;
import org.springframework.stereotype.Service;
 
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
 
@Service
public class TaskService {
 
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository memberRepository;
    private final TaskHistoryRepository historyRepository;
    private final EmailService emailService;
 
    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository,
                       ProjectMemberRepository memberRepository,
                       TaskHistoryRepository historyRepository,
                       EmailService emailService) {
        this.taskRepository    = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository    = userRepository;
        this.memberRepository  = memberRepository;
        this.historyRepository = historyRepository;
        this.emailService      = emailService;
    }
 
    // Creer une tache (ADMIN ou MEMBER uniquement)
    public TaskResponse createTask(CreateTaskRequest request) {
        checkAdminOrMember(request.getProjectId(), request.getCreatedByUserId());
 
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet non trouve"));
 
        Task task = new Task();
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setProject(project);
        task.setPriority(request.getPriority() != null
                ? Priority.valueOf(request.getPriority().toUpperCase())
                : Priority.MEDIUM);
 
        if (request.getDeadline() != null && !request.getDeadline().isEmpty()) {
            task.setDeadline(LocalDate.parse(request.getDeadline()));
        }
 
        if (request.getAssignedToIds() != null && !request.getAssignedToIds().isEmpty()) {
            List<AppUser> users = request.getAssignedToIds().stream()
                .map(id -> userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve")))
                .collect(Collectors.toList());
            task.setAssignedUsers(users);
 
            Task saved = taskRepository.save(task);
 
            // Notifie les assignes a la creation
            users.forEach(u -> emailService.sendTaskAssignment(
                u.getEmail(),
                u.getUsername(),
                saved.getName(),
                project.getName()
            ));
            return toResponse(saved);
        }
 
        return toResponse(taskRepository.save(task));
    }
 
    // Mettre a jour une tache + enregistrer l'historique (ADMIN ou MEMBER)
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tache non trouvee"));
 
        checkAdminOrMember(task.getProject().getId(), request.getUpdatedByUserId());
 
        AppUser updatedBy = userRepository.findById(request.getUpdatedByUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve"));
 
        if (request.getName() != null && !request.getName().equals(task.getName())) {
            saveHistory(task, updatedBy, "name", task.getName(), request.getName());
            task.setName(request.getName());
        }
        if (request.getDescription() != null && !request.getDescription().equals(task.getDescription())) {
            saveHistory(task, updatedBy, "description", task.getDescription(), request.getDescription());
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            TaskStatus newStatus = TaskStatus.valueOf(request.getStatus().toUpperCase());
            if (newStatus != task.getStatus()) {
                saveHistory(task, updatedBy, "status", task.getStatus().name(), newStatus.name());
                task.setStatus(newStatus);
                if (newStatus == TaskStatus.DONE) {
                    task.setCompletionDate(LocalDate.now());
                }
            }
        }
        if (request.getPriority() != null) {
            Priority newPriority = Priority.valueOf(request.getPriority().toUpperCase());
            if (newPriority != task.getPriority()) {
                saveHistory(task, updatedBy, "priority", task.getPriority().name(), newPriority.name());
                task.setPriority(newPriority);
            }
        }
        if (request.getDeadline() != null && !request.getDeadline().isEmpty()) {
            LocalDate newDeadline = LocalDate.parse(request.getDeadline());
            saveHistory(task, updatedBy, "deadline",
                    task.getDeadline() != null ? task.getDeadline().toString() : null,
                    newDeadline.toString());
            task.setDeadline(newDeadline);
        }
        if (request.getAssignedToIds() != null) {
            List<AppUser> users = request.getAssignedToIds().stream()
                .map(id -> userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve")))
                .collect(Collectors.toList());
 
            // Notifie uniquement les nouveaux assignes
            List<Long> oldIds = task.getAssignedUsers().stream()
                    .map(AppUser::getId)
                    .collect(Collectors.toList());
 
            users.stream()
                .filter(u -> !oldIds.contains(u.getId()))
                .forEach(u -> emailService.sendTaskAssignment(
                    u.getEmail(),
                    u.getUsername(),
                    task.getName(),
                    task.getProject().getName()
                ));
 
            task.setAssignedUsers(users);
        }
 
        return toResponse(taskRepository.save(task));
    }
 
    // Recuperer toutes les taches d'un projet
    public List<TaskResponse> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
 
    // Recuperer une tache par id
    public TaskResponse getTaskById(Long taskId) {
        return toResponse(taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tache non trouvee")));
    }
 
    // Historique d'une tache
    public List<TaskHistoryResponse> getTaskHistory(Long taskId) {
        return historyRepository.findByTaskIdOrderByChangedAtDesc(taskId)
                .stream()
                .map(h -> {
                    TaskHistoryResponse r = new TaskHistoryResponse();
                    r.setId(h.getId());
                    r.setFieldName(h.getFieldName());
                    r.setOldValue(h.getOldValue());
                    r.setNewValue(h.getNewValue());
                    r.setChangedByUsername(h.getChangedBy().getUsername());
                    r.setChangedAt(h.getChangedAt());
                    return r;
                })
                .collect(Collectors.toList());
    }
 
    // Verifier que l'utilisateur est ADMIN ou MEMBER
    private void checkAdminOrMember(Long projectId, Long userId) {
        ProjectMember member = memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ForbiddenException("Vous n'etes pas membre de ce projet"));
        if (member.getRole() != Role.ADMIN && member.getRole() != Role.MEMBER) {
            throw new ForbiddenException("Seuls les membres peuvent modifier les taches");
        }
    }
 
    private void saveHistory(Task task, AppUser changedBy, String field, String oldVal, String newVal) {
        historyRepository.save(new TaskHistory(task, changedBy, field, oldVal, newVal));
    }
 
    private TaskResponse toResponse(Task task) {
        TaskResponse r = new TaskResponse();
        r.setId(task.getId());
        r.setName(task.getName());
        r.setDescription(task.getDescription());
        r.setDeadline(task.getDeadline());
        r.setCompletionDate(task.getCompletionDate());
        r.setPriority(task.getPriority().name());
        r.setStatus(task.getStatus().name());
        r.setProjectId(task.getProject().getId());
        r.setCreatedAt(task.getCreatedAt());
        r.setUpdatedAt(task.getUpdatedAt());
        r.setAssignedUsers(
            task.getAssignedUsers().stream()
                .map(u -> new TaskResponse.AssignedUserResponse(u.getId(), u.getUsername()))
                .collect(Collectors.toList())
        );
        return r;
    }
}
