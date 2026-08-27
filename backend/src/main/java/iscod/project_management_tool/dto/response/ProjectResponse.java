package iscod.project_management_tool.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private LocalDate startingDate;
    private LocalDateTime createdAt;

    public ProjectResponse() {}

    public ProjectResponse(Long id, String name, String description, LocalDate startingDate, LocalDateTime createdAt) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.startingDate = startingDate;
        this.createdAt   = createdAt;
    }

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public String getName()                    { return name; }
    public void setName(String n)              { this.name = n; }
    public String getDescription()             { return description; }
    public void setDescription(String d)       { this.description = d; }
    public LocalDate getStartingDate()         { return startingDate; }
    public void setStartingDate(LocalDate d)   { this.startingDate = d; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime c)  { this.createdAt = c; }
}
