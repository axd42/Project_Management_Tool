package iscod.project_management_tool.model;

import java.io.Serializable;
import java.util.Objects;

// Clé composite (project_id + user_id) — obligatoire avec @IdClass
public class ProjectMemberId implements Serializable {

    private Long project;
    private Long user;

    public ProjectMemberId() {}

    public ProjectMemberId(Long project, Long user) {
        this.project = project;
        this.user    = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectMemberId)) return false;
        ProjectMemberId that = (ProjectMemberId) o;
        return Objects.equals(project, that.project) && Objects.equals(user, that.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(project, user);
    }

    public Long getProject()          { return project; }
    public void setProject(Long p)    { this.project = p; }
    public Long getUser()             { return user; }
    public void setUser(Long u)       { this.user = u; }
}
