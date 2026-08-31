package iscod.project_management_tool.model;
 
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
 
import static org.junit.jupiter.api.Assertions.*;
 
class ModelTest {
 
    @Test
    void appUser_gettersSetters() {
        AppUser user = new AppUser("alice", "alice@test.com", "hash");
        user.setId(1L);
        user.setCreatedAt(LocalDateTime.now());
 
        assertEquals(1L, user.getId());
        assertEquals("alice", user.getUsername());
        assertEquals("alice@test.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertNotNull(user.getCreatedAt());
 
        user.setUsername("bob");
        user.setEmail("bob@test.com");
        user.setPasswordHash("newhash");
        assertEquals("bob", user.getUsername());
        assertEquals("bob@test.com", user.getEmail());
    }
 
    @Test
    void appUser_prePersist_setsCreatedAt() {
        AppUser user = new AppUser();
        user.prePersist();
        assertNotNull(user.getCreatedAt());
    }
 
    @Test
    void appUser_defaultConstructor() {
        AppUser user = new AppUser();
        assertNull(user.getId());
        assertNull(user.getUsername());
    }
 
    @Test
    void project_gettersSetters() {
        Project project = new Project("PMT", "desc", LocalDate.of(2025, 1, 1));
        project.setId(1L);
        project.setCreatedAt(LocalDateTime.now());
        project.setMembers(new ArrayList<>());
        project.setTasks(new ArrayList<>());
 
        assertEquals(1L, project.getId());
        assertEquals("PMT", project.getName());
        assertEquals("desc", project.getDescription());
        assertEquals(LocalDate.of(2025, 1, 1), project.getStartingDate());
        assertNotNull(project.getCreatedAt());
        assertNotNull(project.getMembers());
        assertNotNull(project.getTasks());
 
        project.setName("New Name");
        project.setDescription("New desc");
        project.setStartingDate(LocalDate.of(2026, 1, 1));
        assertEquals("New Name", project.getName());
    }
 
    @Test
    void project_prePersist_setsCreatedAt() {
        Project project = new Project();
        project.prePersist();
        assertNotNull(project.getCreatedAt());
    }
 
    @Test
    void project_defaultConstructor() {
        Project project = new Project();
        assertNull(project.getId());
        assertNull(project.getName());
    }
 
    @Test
    void projectMember_gettersSetters() {
        AppUser user = new AppUser("alice", "alice@test.com", "hash");
        Project project = new Project("PMT", "desc", LocalDate.now());
        ProjectMember member = new ProjectMember(project, user, Role.ADMIN);
        member.setJoinedAt(LocalDateTime.now());
 
        assertEquals(project, member.getProject());
        assertEquals(user, member.getUser());
        assertEquals(Role.ADMIN, member.getRole());
        assertNotNull(member.getJoinedAt());
 
        member.setRole(Role.MEMBER);
        assertEquals(Role.MEMBER, member.getRole());
    }
 
    @Test
    void projectMember_prePersist_setsJoinedAt() {
        ProjectMember member = new ProjectMember();
        member.prePersist();
        assertNotNull(member.getJoinedAt());
    }
 
    @Test
    void projectMemberId_equalsAndHashCode() {
        ProjectMemberId id1 = new ProjectMemberId(1L, 2L);
        ProjectMemberId id2 = new ProjectMemberId(1L, 2L);
        ProjectMemberId id3 = new ProjectMemberId(1L, 3L);
 
        assertEquals(id1, id2);
        assertNotEquals(id1, id3);
        assertEquals(id1.hashCode(), id2.hashCode());
 
        id1.setProject(5L);
        id1.setUser(6L);
        assertEquals(5L, id1.getProject());
        assertEquals(6L, id1.getUser());
    }
 
    @Test
    void projectMemberId_defaultConstructor() {
        ProjectMemberId id = new ProjectMemberId();
        assertNull(id.getProject());
        assertNull(id.getUser());
    }
 
    @Test
    void task_gettersSetters() {
        AppUser user = new AppUser("alice", "alice@test.com", "hash");
        Project project = new Project("PMT", "desc", LocalDate.now());
 
        Task task = new Task();
        task.setId(1L);
        task.setName("Task 1");
        task.setDescription("desc");
        task.setDeadline(LocalDate.of(2025, 12, 31));
        task.setCompletionDate(LocalDate.of(2025, 11, 1));
        task.setPriority(Priority.HIGH);
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setProject(project);
        task.setAssignedUsers(List.of(user));
 
        assertEquals(1L, task.getId());
        assertEquals("Task 1", task.getName());
        assertEquals("desc", task.getDescription());
        assertEquals(LocalDate.of(2025, 12, 31), task.getDeadline());
        assertEquals(LocalDate.of(2025, 11, 1), task.getCompletionDate());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(project, task.getProject());
        assertEquals(1, task.getAssignedUsers().size());
    }
 
    @Test
    void task_prePersist_setsTimestamps() {
        Task task = new Task();
        task.prePersist();
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
    }
 
    @Test
    void task_preUpdate_updatesTimestamp() {
        Task task = new Task();
        task.preUpdate();
        assertNotNull(task.getUpdatedAt());
    }
 
    @Test
    void taskHistory_gettersSetters() {
        AppUser user = new AppUser("alice", "alice@test.com", "hash");
        Task task = new Task();
        TaskHistory history = new TaskHistory(task, user, "status", "TODO", "DONE");
        history.setId(1L);
        history.setChangedAt(LocalDateTime.now());
 
        assertEquals(1L, history.getId());
        assertEquals(task, history.getTask());
        assertEquals(user, history.getChangedBy());
        assertEquals("status", history.getFieldName());
        assertEquals("TODO", history.getOldValue());
        assertEquals("DONE", history.getNewValue());
        assertNotNull(history.getChangedAt());
 
        history.setTask(null);
        history.setChangedBy(null);
        history.setFieldName("priority");
        history.setOldValue("LOW");
        history.setNewValue("HIGH");
        assertEquals("priority", history.getFieldName());
        assertEquals("LOW", history.getOldValue());
        assertEquals("HIGH", history.getNewValue());
    }
 
    @Test
    void taskHistory_prePersist_setsChangedAt() {
        TaskHistory history = new TaskHistory();
        history.prePersist();
        assertNotNull(history.getChangedAt());
    }
 
    @Test
    void taskHistory_defaultConstructor() {
        TaskHistory history = new TaskHistory();
        assertNull(history.getId());
        assertNull(history.getFieldName());
    }
 
    @Test
    void role_values() {
        assertEquals(3, Role.values().length);
        assertEquals(Role.ADMIN,    Role.valueOf("ADMIN"));
        assertEquals(Role.MEMBER,   Role.valueOf("MEMBER"));
        assertEquals(Role.OBSERVER, Role.valueOf("OBSERVER"));
    }
 
    @Test
    void priority_values() {
        assertEquals(3, Priority.values().length);
        assertEquals(Priority.HIGH,   Priority.valueOf("HIGH"));
        assertEquals(Priority.MEDIUM, Priority.valueOf("MEDIUM"));
        assertEquals(Priority.LOW,    Priority.valueOf("LOW"));
    }
 
    @Test
    void taskStatus_values() {
        assertEquals(3, TaskStatus.values().length);
        assertEquals(TaskStatus.TODO,        TaskStatus.valueOf("TODO"));
        assertEquals(TaskStatus.IN_PROGRESS, TaskStatus.valueOf("IN_PROGRESS"));
        assertEquals(TaskStatus.DONE,        TaskStatus.valueOf("DONE"));
    }
    
    @Test
    void projectMemberId_equals_sameReference() {
        ProjectMemberId id = new ProjectMemberId(1L, 2L);
        assertEquals(id, id); // this == o
    }

    @Test
    void projectMemberId_equals_differentType() {
        ProjectMemberId id = new ProjectMemberId(1L, 2L);
        assertNotEquals(id, "not a ProjectMemberId"); // 
    }

    @Test
    void projectMemberId_equals_null() {
        ProjectMemberId id = new ProjectMemberId(1L, 2L);
        assertNotEquals(id, null);
    }
}