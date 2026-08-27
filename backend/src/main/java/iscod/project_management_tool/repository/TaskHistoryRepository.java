package iscod.project_management_tool.repository;

import iscod.project_management_tool.model.TaskHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskHistoryRepository extends JpaRepository<TaskHistory, Long> {
    // Historique complet d'une tâche, du plus récent au plus ancien
    List<TaskHistory> findByTaskIdOrderByChangedAtDesc(Long taskId);
}
