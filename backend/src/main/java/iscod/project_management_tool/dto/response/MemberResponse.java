package iscod.project_management_tool.dto.response;

public class MemberResponse {
    private Long userId;
    private String username;
    private String email;
    private String role;

    public MemberResponse() {}

    public MemberResponse(Long userId, String username, String email, String role) {
        this.userId   = userId;
        this.username = username;
        this.email    = email;
        this.role     = role;
    }

    public Long getUserId()              { return userId; }
    public void setUserId(Long id)       { this.userId = id; }
    public String getUsername()          { return username; }
    public void setUsername(String u)    { this.username = u; }
    public String getEmail()             { return email; }
    public void setEmail(String e)       { this.email = e; }
    public String getRole()              { return role; }
    public void setRole(String r)        { this.role = r; }
}
