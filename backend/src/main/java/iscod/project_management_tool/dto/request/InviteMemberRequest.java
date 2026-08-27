package iscod.project_management_tool.dto.request;

public class InviteMemberRequest {
    private String email;      // email du membre a inviter
    private String role;       // ADMIN, MEMBER ou OBSERVER
    private Long requestedByUserId; // id de l'admin qui invite

    public String getEmail()                    { return email; }
    public void setEmail(String e)              { this.email = e; }
    public String getRole()                     { return role; }
    public void setRole(String r)               { this.role = r; }
    public Long getRequestedByUserId()          { return requestedByUserId; }
    public void setRequestedByUserId(Long id)   { this.requestedByUserId = id; }
}
