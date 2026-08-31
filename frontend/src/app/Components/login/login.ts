import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-login',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  private fb          = inject(FormBuilder);
  private userService = inject(UserService);
  private router      = inject(Router);
  private cdr         = inject(ChangeDetectorRef);

  loading = false;
  errorMessage = '';

  form = this.fb.group({
    email:    ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });
  //warning validates
  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control?.invalid && control.touched);
  }
  //soumission formulaire
  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.userService.login({
      email:    this.form.value.email!,
      password: this.form.value.password!
    }).subscribe({
      next: (user) => {
        localStorage.setItem('currentUser', JSON.stringify(user));
        this.router.navigate(['/projects']);
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 404) {
          this.errorMessage = 'Aucun compte trouvé avec cet email.';
        } else if (err.status === 400) {
          this.errorMessage = 'Mot de passe incorrect.';
        } else {
          this.errorMessage = err.error?.message || 'Erreur de connexion.';
        }
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }
}