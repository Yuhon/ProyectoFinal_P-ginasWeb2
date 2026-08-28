import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Auth } from '../service/auth';
import { Router } from '@angular/router';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private router = inject(Router);

  error = signal(false);
  cargando = signal(false);

  loginForm = this.fb.group({
    user: ["", Validators.required],
    password: ["", Validators.required],
  })

  ingresar() {
    if (this.loginForm.valid) {
      const user = this.loginForm.value.user!;
      const password = this.loginForm.value.password!;

      this.error.set(false);
      this.cargando.set(true);

      this.auth.login(user, password).subscribe(exito => {
        this.cargando.set(false);

        if (exito) {
          this.loginForm.reset();
          if (this.auth.rol() === 'ADMIN') {
            this.router.navigate(['/administracion']);
          } else {
            this.router.navigate(['/loged/depositos']);
          }
        } else {
          this.error.set(true);
        }
      });
    }
  }

  logout() {
    this.auth.logout()
  }

  //para el Deactivate 

  salirPagina() {
    return this.loginForm.dirty;
  }

}
