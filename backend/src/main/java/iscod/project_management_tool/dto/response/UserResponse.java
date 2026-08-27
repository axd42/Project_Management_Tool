package iscod.project_management_tool.dto.response;

import java.time.LocalDateTime;

public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private LocalDateTime createdAt;

    public UserResponse() {}

    public UserResponse(Long id, String username, String email, LocalDateTime createdAt) {
        this.id        = id;
        this.username  = username;
        this.email     = email;
        this.createdAt = createdAt;
    }

    // Pas de passwordHash ici — on n'expose jamais le mot de passe
    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public String getUsername()                { return username; }
    public void setUsername(String u)          { this.username = u; }
    public String getEmail()                   { return email; }
    public void setEmail(String e)             { this.email = e; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime c)  { this.createdAt = c; }
}
