import { Component, inject } from '@angular/core';
import { AsyncPipe, CommonModule } from '@angular/common';
import { switchMap, startWith, Subject } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { ProjectService, Project } from '../../services/project-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-projects',
  imports: [FormsModule, NgbModule, CommonModule, AsyncPipe],
  templateUrl: './projects.html',
  styleUrl: './projects.scss'
})
export class Projects {
  private projectService = inject(ProjectService);
  private router = inject(Router);

  newProject: Project = {
    name: '',
    description: '',
    startingDate: this.getTodayDate()
  }; //form

  private reload$ = new Subject<void>(); //rxjs
//observable pour le rechargement réactif
  projects$ = this.reload$.pipe(
    startWith(undefined),
    switchMap(() => this.projectService.getProjects())
  ); 

  onSubmit(): void {
    if (!this.newProject.name || !this.newProject.startingDate) return;

    const currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');

    this.projectService.createProject({
      ...this.newProject,
      createdByUserId: currentUser.id
    }).subscribe({
      next: () => {
        this.resetForm(); //recharge le form
        this.reload$.next();//recharge les projets
      },
      error: (err) => console.error('Erreur creation projet:', err)
    });
  }

  private resetForm(): void {
    this.newProject = {
      name: '',
      description: '',
      startingDate: this.getTodayDate()
    };
  }

  private getTodayDate(): string {
    return new Date().toISOString().split('T')[0];
  }

  openProject(id: number): void {
    this.router.navigate(['/projects', id]);
  }

}
