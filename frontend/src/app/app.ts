import { Component, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { CommonModule } from '@angular/common'; // Pour les *ngIf et *ngFor
import { RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { UserService } from './services/user.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, FormsModule, NgbModule, CommonModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})

export class App {
  private router = inject(Router);
  private userService = inject(UserService);
  showLogout = false;
  currentUsername = signal<string | null>(null);
  isLoginPage = false;

  constructor() {
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe((event: NavigationEnd) => {
      // Affiche le bouton seulement si on n'est pas sur login ou register
      this.showLogout = !['/login', '/register'].includes(event.urlAfterRedirects);
      this.isLoginPage = !['/login', '/register'].includes(event.urlAfterRedirects);//redondant?

      const user = this.userService.getCurrentUser();
      this.currentUsername.set(user?.username ?? null);
    });
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    this.router.navigate(['/login']);
  }

  goToHome(): void {
    this.router.navigate(['/projects']);
  }
  goToDashboard(): void {
    this.router.navigate(['/dashboard']);
  }
}
// export class App implements OnInit {
//   // Injection du service pour choper l'API Java
//   private projectService = inject(ProjectService);

//   // Variables pour stocker les données du front
//   projects: Project[] = [];
  
//   // Objet relié aux champs du formulaire
//   newProject: Project = {
//     name: '',
//     description: '',
//     startingDate: this.getTodayDate() // Date du jour par défaut
//   };

//   // Au démarrage du composant
//   ngOnInit(): void {
//     this.loadProjects();
//   }

//   // Récupère les projets du back
//   loadProjects(): void {
//     this.projectService.getProjects().subscribe({
//       next: (data) => this.projects = data,
//       error: (err) => console.error('Erreur recup projets:', err)
//     });
//   }

//   // Soumission du formulaire de création
//   onSubmit(): void {
//     console.log("déclenché on submit");
    
//     if (!this.newProject.name || !this.newProject.startingDate) {
//       console.log("ECHEC bouton");
//       return;
//     }
//     // Envoi au back
//     this.projectService.createProject(this.newProject).subscribe({
//       next: (createdProject) => {
//         console.log("projet envoyé");
        
//         this.projects.push(createdProject); // Ajoute le nouveau projet à la liste
//         this.resetForm(); // Vide le formulaire
//       },
//       error: (err) => console.error('Erreur creation projet:', err)
//     });
//   }

//   // Remet le formulaire à zéro
//   private resetForm(): void {
//     this.newProject = {
//       name: '',
//       description: '',
//       startingDate: this.getTodayDate()
//     };
//   }

//   // Format de date AAAA-MM-JJ pour l'input HTML5
//   private getTodayDate(): string {
//     return new Date().toISOString().split('T')[0];
//   }
// }