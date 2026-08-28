import { Component, inject } from '@angular/core';
import { RouterLink, Router } from '@angular/router';
import { Auth } from '../service/auth';

@Component({
  imports: [RouterLink],
  selector: 'app-header',
  styleUrl: './header.css',
  templateUrl: './header.html',
})
export class Header {
  private auth = inject(Auth);
  private router = inject(Router);

  estarLogueado() {
    return this.auth.estarLogueado();
  }

  esAdmin() {
    return this.auth.rol() === 'ADMIN';
  }

  nombreUsuario() {
    return this.auth.nombreUsuario();
  }

  cerrarSesion() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
