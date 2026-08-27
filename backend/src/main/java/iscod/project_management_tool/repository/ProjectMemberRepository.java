package iscod.project_management_tool.repository;

import iscod.project_management_tool.model.ProjectMember;
import iscod.project_management_tool.model.ProjectMemberId;
import iscod.project_management_tool.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    // Trouver le rôle d'un user sur un projet précis
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);
    // Tous les membres d'un projet
    List<ProjectMember> findByProjectId(Long projectId);
    // Tous les projets d'un user
    List<ProjectMember> findByUserId(Long userId);
    // Vérifier si un user est déjà membre
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
}
