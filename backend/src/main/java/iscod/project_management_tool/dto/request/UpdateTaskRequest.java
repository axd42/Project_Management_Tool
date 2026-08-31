package iscod.project_management_tool.dto.request;

import java.util.List;

public class UpdateTaskRequest {
    private String name;
    private String description;
    private String deadline;
    private String completionDate;
    private String priority;
    private String status;       // TODO, IN_PROGRESS, DONE
    private Long assignedToId;
    private Long updatedByUserId;
    private List<Long> assignedToIds;
    public List<Long> getAssignedToIds() { return assignedToIds; }
    public void setAssignedToIds(List<Long> ids) { this.assignedToIds = ids; }

    public String getName()                   { return name; }
    public void setName(String n)             { this.name = n; }
    public String getDescription()            { return description; }
    public void setDescription(String d)      { this.description = d; }
    public String getDeadline()               { return deadline; }
    public void setDeadline(String d)         { this.deadline = d; }
    public String getCompletionDate()         { return completionDate; }
    public void setCompletionDate(String d)   { this.completionDate = d; }
    public String getPriority()               { return priority; }
    public void setPriority(String p)         { this.priority = p; }
    public String getStatus()                 { return status; }
    public void setStatus(String s)           { this.status = s; }
    public Long getAssignedToId()             { return assignedToId; }
    public void setAssignedToId(Long id)      { this.assignedToId = id; }
    public Long getUpdatedByUserId()          { return updatedByUserId; }
    public void setUpdatedByUserId(Long id)   { this.updatedByUserId = id; }
}
