import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConsumoApi, Usuario, Movimiento } from '../service/consumo-api';

@Component({
  imports: [CommonModule, ReactiveFormsModule],
  selector: 'app-administracion',
  styleUrl: './administracion.css',
  templateUrl: './administracion.html',
})
export class Administracion implements OnInit {

  private api = inject(ConsumoApi);
  private fb = inject(FormBuilder);

  usuarios = signal<Usuario[]>([]);
  movimientos = signal<Movimiento[]>([]);
  error = signal('');

  mensajeUsuario = signal('');
  errorUsuario = signal('');

  usuarioForm = this.fb.group({
    nombre: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    contrasenia: ['', [Validators.required, Validators.minLength(8)]],
    rol: ['CLIENTE', Validators.required],
    saldo: [0, [Validators.required, Validators.min(0)]],
  });

  totalDepositos = computed(() =>
    this.movimientos()
      .filter(m => m.tipo.toLowerCase().startsWith('dep'))
      .reduce((acc, m) => acc + m.monto, 0)
  );

  totalRetiros = computed(() =>
    this.movimientos()
      .filter(m => m.tipo.toLowerCase().startsWith('ret'))
      .reduce((acc, m) => acc + m.monto, 0)
  );

  ngOnInit(): void {
    this.cargarUsuarios();

    this.api.obtenerMovimientos().subscribe({
      next: data => this.movimientos.set(data),
      error: () => this.movimientos.set([])
    });
  }

  cargarUsuarios() {
    this.api.obtenerTodosUsuarios().subscribe({
      next: data => this.usuarios.set(data),
      error: () => this.error.set('No se pudo cargar la lista de usuarios')
    });
  }

  crearUsuario() {
    if (!this.usuarioForm.valid) return;

    this.mensajeUsuario.set('');
    this.errorUsuario.set('');

    const nuevoUsuario = {
      nombre: this.usuarioForm.value.nombre!,
      email: this.usuarioForm.value.email!,
      contrasenia: this.usuarioForm.value.contrasenia!,
      rol: this.usuarioForm.value.rol!,
      saldo: this.usuarioForm.value.saldo!,
    };

    this.api.crearUsuario(nuevoUsuario).subscribe({
      next: () => {
        this.mensajeUsuario.set('Usuario creado correctamente');
        this.usuarioForm.reset({ nombre: '', email: '', contrasenia: '', rol: 'CLIENTE', saldo: 0 });
        this.cargarUsuarios();
      },
      error: (err) => {
        // El backend devuelve un objeto de errores de validación o { error: "..." }
        const cuerpo = err?.error;
        const msg = cuerpo?.error ?? Object.values(cuerpo ?? {}).join(', ') ?? 'No se pudo crear el usuario';
        this.errorUsuario.set(msg);
      }
    });
  }
}
