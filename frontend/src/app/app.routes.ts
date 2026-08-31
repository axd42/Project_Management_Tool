import { Routes } from '@angular/router';
import { Login } from './Components/login/login';
import { Register } from './Components/register/register';
import { Projects } from './Components/projects/projects';
import { authGuard } from './auth.guard';
import { ProjectItem } from './Components/project-item/project-item';
import { TaskItem } from './Components/task-item/task-item';
import { Dashboard } from './Components/dashboard/dashboard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login',    component: Login },
  { path: 'register', component: Register },
  { path: 'projects', component: Projects, canActivate: [authGuard] },
  { path: 'projects/:id', component: ProjectItem, canActivate: [authGuard] },
  { path: 'projects/:projectId/tasks/:taskId', component: TaskItem, canActivate: [authGuard] },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
];
