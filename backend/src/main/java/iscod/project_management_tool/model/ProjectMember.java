package iscod.project_management_tool.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_member")
@IdClass(ProjectMemberId.class)
public class ProjectMember {

    @Id
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;

    // Rôle de l'utilisateur sur ce projet précis
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    @PrePersist
    public void prePersist() {
        this.joinedAt = LocalDateTime.now();
    }

    public ProjectMember() {}

    public ProjectMember(Project project, AppUser user, Role role) {
        this.project = project;
        this.user    = user;
        this.role    = role;
    }

    public Project getProject()               { return project; }
    public void setProject(Project p)         { this.project = p; }
    public AppUser getUser()                  { return user; }
    public void setUser(AppUser u)            { this.user = u; }
    public Role getRole()                     { return role; }
    public void setRole(Role r)               { this.role = r; }
    public LocalDateTime getJoinedAt()        { return joinedAt; }
    public void setJoinedAt(LocalDateTime j)  { this.joinedAt = j; }
}
