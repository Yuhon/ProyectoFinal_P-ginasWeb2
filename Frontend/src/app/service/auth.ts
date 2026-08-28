import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, tap } from 'rxjs';

export interface UsuarioLogueado {
    id: number;
    nombre: string;
    email: string;
    rol: string;
    saldo: number;
}

@Injectable({ providedIn: 'root' })
export class Auth {

    private http = inject(HttpClient);
    private url = 'http://localhost:8080/api/auth';

    // Llama al endpoint real /api/auth/login del backend (valida contraseña con BCrypt).
    // Si es correcto, guarda las credenciales (Basic Auth) y los datos del usuario en localStorage.
    login(nombre: string, contrasenia: string): Observable<boolean> {
        return this.http.post<UsuarioLogueado>(`${this.url}/login`, { nombre, contrasenia }).pipe(
            tap(usuario => {
                const credenciales = btoa(`${nombre}:${contrasenia}`);
                localStorage.setItem('token', credenciales);
                localStorage.setItem('rol', usuario.rol);
                localStorage.setItem('usuarioId', String(usuario.id));
                localStorage.setItem('nombreUsuario', usuario.nombre);
            }),
            map(() => true),
            catchError(() => of(false))
        );
    }

    logout() {
        localStorage.removeItem('token');
        localStorage.removeItem('rol');
        localStorage.removeItem('usuarioId');
        localStorage.removeItem('nombreUsuario');
    }

    estarLogueado(): boolean {
        return localStorage.getItem('token') !== null;
    }

    rol(): string | null {
        return localStorage.getItem('rol');
    }

    usuarioId(): number {
        return Number(localStorage.getItem('usuarioId'));
    }

    nombreUsuario(): string | null {
        return localStorage.getItem('nombreUsuario');
    }
}
