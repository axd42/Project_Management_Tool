import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AssignedUser {
  userId: number;
  username: string;
}

export interface Task {
  id?: number;
  name: string;
  description?: string;
  deadline?: string;
  completionDate?: string;
  priority: string;
  status: string;
  projectId: number;
  assignedToIds?: number[];    
  assignedUsers?: AssignedUser[]; 
  assignedToUsername?: string;
  updatedByUserId?: number;
  createdByUserId?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TaskHistory {
  id: number;
  fieldName: string;
  oldValue: string;
  newValue: string;
  changedByUsername: string;
  changedAt: string;
}

// tous les appel shttp typés
@Injectable({ providedIn: 'root' })
export class TaskService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/tasks';

  getTasksByProject(projectId: number): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.apiUrl}/project/${projectId}`);
  }

  getTaskById(id: number): Observable<Task> {
    return this.http.get<Task>(`${this.apiUrl}/${id}`);
  }

  createTask(task: Partial<Task>): Observable<Task> {
    return this.http.post<Task>(this.apiUrl, task);
  }

  updateTask(id: number, task: Partial<Task>): Observable<Task> {
    return this.http.put<Task>(`${this.apiUrl}/${id}`, task);
  }

  getTaskHistory(id: number): Observable<TaskHistory[]> {
    return this.http.get<TaskHistory[]>(`${this.apiUrl}/${id}/history`);
  }
}