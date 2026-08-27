package iscod.project_management_tool.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "starting_date", nullable = false)
    private LocalDate startingDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Un projet a plusieurs membres via la table pivot project_member
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<ProjectMember> members;

    // Un projet a plusieurs tâches
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<Task> tasks;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public Project() {}

    public Project(String name, String description, LocalDate startingDate) {
        this.name         = name;
        this.description  = description;
        this.startingDate = startingDate;
    }

    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }
    public String getName()                       { return name; }
    public void setName(String name)              { this.name = name; }
    public String getDescription()                { return description; }
    public void setDescription(String d)          { this.description = d; }
    public LocalDate getStartingDate()            { return startingDate; }
    public void setStartingDate(LocalDate d)      { this.startingDate = d; }
    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime c)     { this.createdAt = c; }
    public List<ProjectMember> getMembers()       { return members; }
    public void setMembers(List<ProjectMember> m) { this.members = m; }
    public List<Task> getTasks()                  { return tasks; }
    public void setTasks(List<Task> t)            { this.tasks = t; }
}
