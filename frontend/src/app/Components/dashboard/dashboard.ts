import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Task, TaskService } from '../../services/task-service';
import { ProjectService } from '../../services/project-service';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {
  private taskService    = inject(TaskService);
  private projectService = inject(ProjectService);
  private router         = inject(Router);

  allTasks    = signal<Task[]>([]);
  showMyOnly  = signal(false);
  currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');

  readonly statuses = [
    { key: 'TODO',        label: '📋 À faire',  header: 'bg-secondary' },
    { key: 'IN_PROGRESS', label: '⚙️ En cours', header: 'bg-warning text-dark' },
    { key: 'DONE',        label: '✅ Terminé',   header: 'bg-success' }
  ];

  ngOnInit(): void {
    // récupère les projets de l'user puis toutes leurs tâches
    this.projectService.getProjectsByUser(this.currentUser.id).subscribe({
      next: (projects) => {
        if (projects.length === 0) return;

        forkJoin(
          projects.map(p => this.taskService.getTasksByProject(p.id!))
        ).subscribe({
          next: (taskArrays) => {
            // tableau de tableaux --> un seul tableau
            this.allTasks.set(taskArrays.flat());
          },
          error: (err) => console.error('Erreur chargement taches:', err)
        });
      },
      error: (err) => console.error('Erreur chargement projets:', err)
    });
  }
  // filtre des taches de l'usr
  get displayedTasks(): Task[] {
    if (!this.showMyOnly()) return this.allTasks();
    return this.allTasks().filter(t =>
      t.assignedUsers?.some(u => u.userId === this.currentUser.id)
    );
  }

  tasksByStatus(status: string): Task[] {
    return this.displayedTasks.filter(t => t.status === status);
  }

  openTask(task: Task): void {
    this.router.navigate(['/projects', task.projectId, 'tasks', task.id]);
  }

  toggleFilter(): void {
    this.showMyOnly.set(!this.showMyOnly());
  }
}
