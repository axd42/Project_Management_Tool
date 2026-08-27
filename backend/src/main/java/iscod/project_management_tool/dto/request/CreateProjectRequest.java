package iscod.project_management_tool.dto.request;

public class CreateProjectRequest {
    private String name;
    private String description;
    private String startingDate;
    private Long createdByUserId; // id du createur -> sera ADMIN automatiquement

    public String getName()                  { return name; }
    public void setName(String n)            { this.name = n; }
    public String getDescription()           { return description; }
    public void setDescription(String d)     { this.description = d; }
    public String getStartingDate()          { return startingDate; }
    public void setStartingDate(String d)    { this.startingDate = d; }
    public Long getCreatedByUserId()         { return createdByUserId; }
    public void setCreatedByUserId(Long id)  { this.createdByUserId = id; }
}
