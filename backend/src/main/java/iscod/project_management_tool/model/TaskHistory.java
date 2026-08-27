package iscod.project_management_tool.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_history")
public class TaskHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quelle tâche a été modifiée
    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    // Qui a fait la modification
    @ManyToOne
    @JoinColumn(name = "changed_by_id", nullable = false)
    private AppUser changedBy;

    // Quel champ a changé (ex: "status", "priority", "assignedTo")
    @Column(name = "field_name", nullable = false, length = 50)
    private String fieldName;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "changed_at")
    private LocalDateTime changedAt;

    @PrePersist
    public void prePersist() {
        this.changedAt = LocalDateTime.now();
    }

    public TaskHistory() {}

    // Constructeur pratique pour créer une entrée d'historique en une ligne
    public TaskHistory(Task task, AppUser changedBy, String fieldName, String oldValue, String newValue) {
        this.task      = task;
        this.changedBy = changedBy;
        this.fieldName = fieldName;
        this.oldValue  = oldValue;
        this.newValue  = newValue;
    }

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public Task getTask()                      { return task; }
    public void setTask(Task t)                { this.task = t; }
    public AppUser getChangedBy()              { return changedBy; }
    public void setChangedBy(AppUser u)        { this.changedBy = u; }
    public String getFieldName()               { return fieldName; }
    public void setFieldName(String f)         { this.fieldName = f; }
    public String getOldValue()                { return oldValue; }
    public void setOldValue(String v)          { this.oldValue = v; }
    public String getNewValue()                { return newValue; }
    public void setNewValue(String v)          { this.newValue = v; }
    public LocalDateTime getChangedAt()        { return changedAt; }
    public void setChangedAt(LocalDateTime c)  { this.changedAt = c; }
}
