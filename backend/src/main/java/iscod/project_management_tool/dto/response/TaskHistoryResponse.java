package iscod.project_management_tool.dto.response;

import java.time.LocalDateTime;

public class TaskHistoryResponse {
    private Long id;
    private String fieldName;
    private String oldValue;
    private String newValue;
    private String changedByUsername;
    private LocalDateTime changedAt;

    public TaskHistoryResponse() {}

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public String getFieldName()                 { return fieldName; }
    public void setFieldName(String f)           { this.fieldName = f; }
    public String getOldValue()                  { return oldValue; }
    public void setOldValue(String v)            { this.oldValue = v; }
    public String getNewValue()                  { return newValue; }
    public void setNewValue(String v)            { this.newValue = v; }
    public String getChangedByUsername()         { return changedByUsername; }
    public void setChangedByUsername(String u)   { this.changedByUsername = u; }
    public LocalDateTime getChangedAt()          { return changedAt; }
    public void setChangedAt(LocalDateTime c)    { this.changedAt = c; }
}
