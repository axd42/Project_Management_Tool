import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { forkJoin } from 'rxjs';
import { ProjectService, Project, Member } from '../../services/project-service';
import { TaskService, Task } from '../../services/task-service';
import { TaskItem } from '../task-item/task-item';
import { FormsModule } from '@angular/forms';
import { email } from '@angular/forms/signals';

@Component({
  selector: 'app-project-item',
  imports: [CommonModule, TaskItem, FormsModule],
  templateUrl: './project-item.html',
  styleUrl: './project-item.scss'
})
export class ProjectItem implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private projectService = inject(ProjectService);
  private taskService = inject(TaskService);
  

  project = signal<Project | null>(null);
  members = signal<Member[]>([]);
  currentUserRole = signal<string | null>(null);
  tasks = signal<Task[]>([]);
  showTaskForm = signal(false);
  showInviteForm = signal(false);
  inviteEmail = '';
  inviteRole = 'MEMBER';
  newTaskSelectedIds = signal<number[]>([]);
  newTask = signal<Partial<Task>>({
    name: '',
    description: '',
    deadline: '',
    priority: 'MEDIUM',
    status: 'TODO'
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    // Charge projet + membres en parallèle
    forkJoin({
      project: this.projectService.getProjectById(id),
      members: this.projectService.getMembers(id),
      tasks: this.taskService.getTasksByProject(id),
    }).subscribe({
      next: ({ project, members, tasks }) => {
        this.project.set(project);
        this.members.set(members);
        this.tasks.set(tasks);

        const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
        const member = members.find(m => m.userId === currentUser.id);
        this.currentUserRole.set(member?.role ?? null);
      },
      error: (err) => console.error('Erreur chargement:', err)
    });
  }

  toggleTaskForm(): void {
    this.showTaskForm.set(!this.showTaskForm());
  }

  toggleInviteForm(): void {
    this.showInviteForm.set(!this.showInviteForm());
  }

  submitTask(): void {
  const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
  const id = Number(this.route.snapshot.paramMap.get('id'));

  this.taskService.createTask({
    ...this.newTask(),
    projectId:       id,
    createdByUserId: currentUser.id,
    assignedToIds:   this.newTaskSelectedIds()
  }).subscribe({
    next: (task) => {
      this.tasks.update(tasks => [...tasks, task]);
      this.showTaskForm.set(false);
      this.newTask.set({ name: '', description: '', deadline: '', priority: 'MEDIUM' });
      this.newTaskSelectedIds.set([]);
    },
    error: (err) => console.error('Erreur création tâche:', err)
  });
}

  submitInvite(): void {
    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.projectService.inviteMember(id, {
      email: this.inviteEmail,
      role: this.inviteRole,
      requestedByUserId: currentUser.id
    }).subscribe({
      next: (member) => {
        this.members.update(m => [...m, member]);
        this.showInviteForm.set(false);
        this.inviteEmail = '';

      },
      error: (err) => { console.error('Erreur invitation:', err), alert(err.error.message) }

    });
  }

  onTaskUpdated(updatedTask: Task): void {
    this.tasks.update(tasks =>
      tasks.map(t => t.id === updatedTask.id ? updatedTask : t)
    );
  }

  updateMemberRole(member: any, newRole: string): void {
    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.projectService.updateMemberRole(id, member.userId, {
      role: newRole,
      requestedByUserId: currentUser.id
    }).subscribe({
      next: (updated) => {
        this.members.update(members =>
          members.map(m => m.userId === updated.userId ? updated : m)
        );
      },
      error: (err) => console.error('Erreur update role:', err)
    });
  }

  removeMember(member: any): void {
    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.projectService.removeMember(id, member.userId, currentUser.id).subscribe({
      next: () => {
        this.members.update(members => members.filter(m => m.userId !== member.userId));
      },
      error: (err) => console.error('Erreur suppression membre:', err)
    });
  }

  goBack(): void {
    this.router.navigate(['/projects']);
  }

  isNewTaskAssigned(userId: number): boolean {
    return this.newTaskSelectedIds().includes(userId);
  }

  toggleNewTaskAssignment(userId: number, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) {
      this.newTaskSelectedIds.update(ids => [...ids, userId]);
    } else {
      this.newTaskSelectedIds.update(ids => ids.filter(id => id !== userId));
    }
    this.newTask.update(t => ({ ...t, assignedToIds: this.newTaskSelectedIds() }));
  }
}