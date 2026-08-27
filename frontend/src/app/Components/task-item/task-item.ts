import { Component, Input, Output, EventEmitter, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Task, TaskService, TaskHistory } from '../../services/task-service';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ProjectService } from '../../services/project-service';


@Component({
  selector: 'app-task-item',
  imports: [CommonModule, FormsModule],
  templateUrl: './task-item.html',
  styleUrl: './task-item.scss'
})
export class TaskItem {
  // @Input() task!: Task;
  @Input() members: any[] = [];
  @Input() userRole: string | null = null;
  @Input() projectId!: number;
  @Output() taskUpdated = new EventEmitter<Task>();
  taskHistory = signal<TaskHistory[]>([]);
  isDetailPage = signal(false);

  private route = inject(ActivatedRoute);
  private taskService = inject(TaskService);
  private router = inject(Router);
  private projectService = inject(ProjectService);

  readonly statuses = ['TODO', 'IN_PROGRESS', 'DONE'];
  private taskSignal = signal<Task | null>(null);
  showEditForm = signal(false);
  editTask = signal<Partial<Task>>({});
  selectedUserIds = signal<number[]>([]);

  get task(): Task { return this.taskSignal()!; }
  @Input() set task(value: Task) { this.taskSignal.set(value); }

  ngOnInit(): void {
    const taskId = Number(this.route.snapshot.paramMap.get('taskId'));
    const projectId = Number(this.route.snapshot.paramMap.get('projectId'));

    // Si on arrive via l'URL (page solo), on charge les données
    if (taskId) {
      const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
      this.isDetailPage.set(true);
      forkJoin({
        task: this.taskService.getTaskById(taskId),
        history: this.taskService.getTaskHistory(taskId),
        members: this.projectService.getMembers(projectId)
      }).subscribe({
        next: ({ task, history, members }) => {
          this.taskSignal.set(task);
          this.taskHistory.set(history);
          this.members = members;
          const member = members.find(m => m.userId === currentUser.id);
          this.userRole = member?.role ?? null;
          this.task = task;
          this.taskHistory.set(history);
        },
        error: (err) => console.error('Erreur:', err)
      });
    }
  }

  toggleEdit(): void {
    const currentIds = this.task.assignedUsers?.map(u => u.userId) ?? [];
    this.editTask.set({
      name: this.task.name,
      description: this.task.description,
      deadline: this.task.deadline,
      priority: this.task.priority,
      assignedToIds: currentIds
    });
    this.selectedUserIds.set(currentIds);
    this.showEditForm.set(!this.showEditForm());
  }

  isAssigned(userId: number): boolean {
    return this.selectedUserIds().includes(userId);
  }

  toggleAssignment(userId: number, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) {
      this.selectedUserIds.update(ids => [...ids, userId]);
    } else {
      this.selectedUserIds.update(ids => ids.filter(id => id !== userId));
    }
    this.editTask.update(t => ({ ...t, assignedToIds: this.selectedUserIds() }));
  }

  submitEdit(): void {
    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');

    this.taskService.updateTask(this.task.id!, {
      ...this.editTask(),
      updatedByUserId: currentUser.id
    }).subscribe({
      next: (updated) => {
        this.taskUpdated.emit(updated);
        this.showEditForm.set(false);
      },
      error: (err) => console.error('Erreur update:', err)
    });
  }

  nextStatus(): void {
    const currentIndex = this.statuses.indexOf(this.task.status);
    const next = this.statuses[(currentIndex + 1) % this.statuses.length];
    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');

    this.taskService.updateTask(this.task.id!, {
      ...this.task,
      status: next,
      updatedByUserId: currentUser.id
    }).subscribe({
      next: (updated) => {
        this.taskSignal.set(updated);
        this.taskUpdated.emit(updated);
      },
      error: (err) => console.error('Erreur update:', err)
    });
  }

  openDetail(): void {
    this.router.navigate(['/projects', this.projectId, 'tasks', this.task.id]);
  }

  goBackToProject(): void {
    const projectId = this.route.snapshot.paramMap.get('projectId') 
    ?? this.projectId;
    this.router.navigate(['/projects', projectId]);
  }
}