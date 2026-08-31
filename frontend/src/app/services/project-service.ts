import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Modele pour un projet
export interface Project {
  id?: number;
  name: string;
  description: string;
  startingDate: string;
  createdByUserId?: number;
}

export interface Member {
  userId: number;
  username: string;
  email: string;
  role: string;
}

export interface InviteMemberRequest {
  email: string;
  role: string;
  requestedByUserId: number;
}

@Injectable({
  providedIn: 'root'
})
export class ProjectService {
  // Injection du client HTTP d'Angular
  private http = inject(HttpClient);

  // URL de l'API Spring Boot
  private apiUrl = 'http://localhost:8080/api/projects';

  // GET : Recupere la liste des projets
  getProjects(): Observable<Project[]> {
    return this.http.get<Project[]>(this.apiUrl);
  }

  getProjectById(id: number): Observable<Project> {
    return this.http.get<Project>(`${this.apiUrl}/${id}`);
  }

  getProjectsByUser(userId: number): Observable<Project[]> {
    return this.http.get<Project[]>(`${this.apiUrl}/user/${userId}`);
  }

  // POST : Cree un nouveau projet
  createProject(project: Project): Observable<Project> {
    return this.http.post<Project>(this.apiUrl, project);
  }

  getMembers(projectId: number): Observable<Member[]> {
    return this.http.get<Member[]>(`${this.apiUrl}/${projectId}/members`);
  }


  inviteMember(projectId: number, request: InviteMemberRequest): Observable<Member> {
    return this.http.post<Member>(`${this.apiUrl}/${projectId}/members`, request);
  }

  updateMemberRole(projectId: number, userId: number, request: { role: string, requestedByUserId: number }): Observable<Member> {
    return this.http.put<Member>(`${this.apiUrl}/${projectId}/members/${userId}`, request);
  }

  removeMember(projectId: number, userId: number, requestedByUserId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${projectId}/members/${userId}?requestedByUserId=${requestedByUserId}`);
  }
}