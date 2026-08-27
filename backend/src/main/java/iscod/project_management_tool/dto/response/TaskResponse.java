package iscod.project_management_tool.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskResponse {
    private Long id;
    private String name;
    private String description;
    private LocalDate deadline;
    private LocalDate completionDate;
    private String priority;
    private String status;
    private Long projectId;
    private List<AssignedUserResponse> assignedUsers = new ArrayList<>();
    
    public static class AssignedUserResponse {
        private Long userId;
        private String username;

        public AssignedUserResponse(Long userId, String username) {
            this.userId   = userId;
            this.username = username;
        }
        public Long getUserId()      { return userId; }
        public String getUsername()  { return username; }
    }

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    
    public TaskResponse() {}

    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }
    public String getName()                        { return name; }
    public void setName(String n)                  { this.name = n; }
    public String getDescription()                 { return description; }
    public void setDescription(String d)           { this.description = d; }
    public LocalDate getDeadline()                 { return deadline; }
    public void setDeadline(LocalDate d)           { this.deadline = d; }
    public LocalDate getCompletionDate()           { return completionDate; }
    public void setCompletionDate(LocalDate d)     { this.completionDate = d; }
    public String getPriority()                    { return priority; }
    public void setPriority(String p)              { this.priority = p; }
    public String getStatus()                      { return status; }
    public void setStatus(String s)                { this.status = s; }
    public Long getProjectId()                     { return projectId; }
    public void setProjectId(Long id)              { this.projectId = id; }
    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void setCreatedAt(LocalDateTime c)      { this.createdAt = c; }
    public LocalDateTime getUpdatedAt()            { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u)      { this.updatedAt = u; }
    public void setAssignedUsers(List<AssignedUserResponse> users) { this.assignedUsers = users; }
    public List<AssignedUserResponse> getAssignedUsers()           { return assignedUsers; }
}
