import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { UserService } from './services/user.service';
//gardien de l'auth, YSNP!
export const authGuard: CanActivateFn = () => {
  const userService = inject(UserService);
  const router      = inject(Router);

  if (userService.isLoggedIn()) {
    return true; // accès autorisé
  }

  router.navigate(['/login']);
  return false; // accès refusé
};