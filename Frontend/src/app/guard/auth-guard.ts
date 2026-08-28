import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../service/auth';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const auth = inject(Auth)

  if (auth.estarLogueado() && auth.rol() === 'ADMIN') {
    return true;
  } else {
    alert("No tienes los permisos para poder entrar");
    return router.navigate(["/login"])
  }
};
