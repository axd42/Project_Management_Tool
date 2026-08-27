package iscod.project_management_tool.dto.request;

import java.util.List;

public class CreateTaskRequest {
    private String name;
    private String description;
    private String deadline;
    private String priority;     // HIGH, MEDIUM, LOW
    private Long projectId;
    private Long assignedToId;   // nullable
    private Long createdByUserId;
    private List<Long> assignedToIds;
    public List<Long> getAssignedToIds()         { return assignedToIds; }
    public void setAssignedToIds(List<Long> ids) { this.assignedToIds = ids; }

    public String getName()                  { return name; }
    public void setName(String n)            { this.name = n; }
    public String getDescription()           { return description; }
    public void setDescription(String d)     { this.description = d; }
    public String getDeadline()              { return deadline; }
    public void setDeadline(String d)        { this.deadline = d; }
    public String getPriority()              { return priority; }
    public void setPriority(String p)        { this.priority = p; }
    public Long getProjectId()               { return projectId; }
    public void setProjectId(Long id)        { this.projectId = id; }
    public Long getAssignedToId()            { return assignedToId; }
    public void setAssignedToId(Long id)     { this.assignedToId = id; }
    public Long getCreatedByUserId()         { return createdByUserId; }
    public void setCreatedByUserId(Long id)  { this.createdByUserId = id; }
}
