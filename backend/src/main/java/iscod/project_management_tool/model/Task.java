package iscod.project_management_tool.model;
 
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
 
@Entity
@Table(name = "task")
public class Task {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false, length = 100)
    private String name;
 
    @Column(columnDefinition = "TEXT")
    private String description;
 
    private LocalDate deadline;
 
    @Column(name = "completion_date")
    private LocalDate completionDate;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;
 
    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
 
    // Relation many-to-many avec AppUser via table task_assignment
    @ManyToMany
    @JoinTable(
        name = "task_assignment",
        joinColumns = @JoinColumn(name = "task_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<AppUser> assignedUsers = new ArrayList<>();
 
    @Column(name = "created_at")
    private LocalDateTime createdAt;
 
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
 
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
 
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
 
    public Task() {}
 
    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }
    public String getName()                       { return name; }
    public void setName(String n)                 { this.name = n; }
    public String getDescription()                { return description; }
    public void setDescription(String d)          { this.description = d; }
    public LocalDate getDeadline()                { return deadline; }
    public void setDeadline(LocalDate d)          { this.deadline = d; }
    public LocalDate getCompletionDate()          { return completionDate; }
    public void setCompletionDate(LocalDate c)    { this.completionDate = c; }
    public Priority getPriority()                 { return priority; }
    public void setPriority(Priority p)           { this.priority = p; }
    public TaskStatus getStatus()                 { return status; }
    public void setStatus(TaskStatus s)           { this.status = s; }
    public Project getProject()                   { return project; }
    public void setProject(Project p)             { this.project = p; }
    public List<AppUser> getAssignedUsers()       { return assignedUsers; }
    public void setAssignedUsers(List<AppUser> u) { this.assignedUsers = u; }
    public LocalDateTime getCreatedAt()           { return createdAt; }
    public LocalDateTime getUpdatedAt()           { return updatedAt; }
}