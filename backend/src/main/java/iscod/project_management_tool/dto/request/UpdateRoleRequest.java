package iscod.project_management_tool.dto.request;

public class UpdateRoleRequest {
    private String role;            // nouveau role
    private Long requestedByUserId; // id de l'admin qui change le role

    public String getRole()                    { return role; }
    public void setRole(String r)              { this.role = r; }
    public Long getRequestedByUserId()         { return requestedByUserId; }
    public void setRequestedByUserId(Long id)  { this.requestedByUserId = id; }
}
