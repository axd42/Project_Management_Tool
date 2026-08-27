package iscod.project_management_tool.repository;

import iscod.project_management_tool.model.Task;
import iscod.project_management_tool.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Toutes les tâches d'un projet
    List<Task> findByProjectId(Long projectId);
    // Tâches d'un projet filtrées par statut (pour le tableau de bord)
    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);
}
