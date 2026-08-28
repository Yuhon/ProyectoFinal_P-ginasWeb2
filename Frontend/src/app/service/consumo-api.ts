import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Usuario {
    id?: number;
    nombre: string;
    email: string;
    rol: string;
    saldo: number;
}

export interface Movimiento {
    id?: number;
    tipo: string;
    monto: number;
    fecha?: string;
    descripcion: string;
    usuario?: Usuario;
}

@Injectable({ providedIn: 'root' })
export class ConsumoApi {

    private http = inject(HttpClient);
    private urlUsuarios = 'http://localhost:8080/api/usuarios';
    private urlMovimientos = 'http://localhost:8080/api/movimientos';

    // ---- Usuarios (gestión: solo ADMIN) ----

    obtenerTodosUsuarios() {
        return this.http.get<Usuario[]>(this.urlUsuarios);
    }

    obtenerUsuarioPorId(id: number) {
        return this.http.get<Usuario>(`${this.urlUsuarios}/${id}`);
    }

    // Perfil del usuario actualmente logueado (Admin o Cliente)
    obtenerMiPerfil() {
        return this.http.get<Usuario>(`${this.urlUsuarios}/me`);
    }

    crearUsuario(usuario: Usuario & { contrasenia: string }) {
        return this.http.post<any>(this.urlUsuarios, usuario);
    }

    actualizarUsuario(id: number, usuario: any) {
        return this.http.put<any>(`${this.urlUsuarios}/${id}`, usuario);
    }

    eliminarUsuario(id: number) {
        return this.http.delete(`${this.urlUsuarios}/${id}`);
    }

    // ---- Movimientos (CRUD) ----

    obtenerMovimientos() {
        return this.http.get<Movimiento[]>(this.urlMovimientos);
    }

    obtenerMovimientosPorUsuario(idUsuario: number) {
        return this.http.get<Movimiento[]>(`${this.urlMovimientos}/usuario/${idUsuario}`);
    }

    crearMovimiento(idUsuario: number, movimiento: Partial<Movimiento>) {
        return this.http.post<any>(`${this.urlMovimientos}/usuario/${idUsuario}`, movimiento);
    }

    // Transferencia: el origen siempre es el usuario logueado (lo resuelve el backend).
    // "destino" puede ser el id o el nombre de usuario de la cuenta destino.
    transferir(destino: string, monto: number) {
        return this.http.post<any>(`${this.urlMovimientos}/transferir`, { destino, monto });
    }

    eliminarMovimiento(id: number) {
        return this.http.delete<any>(`${this.urlMovimientos}/${id}`);
    }
}
