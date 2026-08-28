import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConsumoApi, Movimiento } from '../service/consumo-api';
import { Auth } from '../service/auth';

@Component({
  imports: [CommonModule, ReactiveFormsModule],
  selector: 'app-depositos',
  styleUrl: './depositos.css',
  templateUrl: './depositos.html',
})
export class Depositos implements OnInit {

  private fb = inject(FormBuilder);
  private api = inject(ConsumoApi);
  private auth = inject(Auth);

  movimientos = signal<Movimiento[]>([]);
  mensaje = signal('');
  error = signal('');

  // Reporte simple: total de depósitos, total de retiros y saldo actual del usuario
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

  movimientoForm = this.fb.group({
    tipo: ['Depósito', Validators.required],
    monto: [0, [Validators.required, Validators.min(0.01)]],
    descripcion: ['', [Validators.required, Validators.maxLength(250)]],
  });

  transferForm = this.fb.group({
    destino: ['', Validators.required],
    monto: [0, [Validators.required, Validators.min(0.01)]],
  });

  mensajeTransfer = signal('');
  errorTransfer = signal('');

  ngOnInit(): void {
    this.cargarMovimientos();
  }

  cargarMovimientos() {
    const idUsuario = this.auth.usuarioId();
    this.api.obtenerMovimientosPorUsuario(idUsuario).subscribe({
      next: data => this.movimientos.set(data),
      error: () => this.movimientos.set([]) // no hay movimientos aún
    });
  }

  registrarMovimiento() {
    if (!this.movimientoForm.valid) return;

    this.mensaje.set('');
    this.error.set('');

    const idUsuario = this.auth.usuarioId();
    const nuevoMovimiento = {
      tipo: this.movimientoForm.value.tipo!,
      monto: this.movimientoForm.value.monto!,
      descripcion: this.movimientoForm.value.descripcion!,
    };

    this.api.crearMovimiento(idUsuario, nuevoMovimiento).subscribe({
      next: () => {
        this.mensaje.set('Movimiento registrado correctamente');
        this.movimientoForm.reset({ tipo: 'Depósito', monto: 0, descripcion: '' });
        this.cargarMovimientos();
      },
      error: (err) => {
        this.error.set(err?.error?.error ?? 'No se pudo registrar el movimiento');
      }
    });
  }

  transferirDinero() {
    if (!this.transferForm.valid) return;

    this.mensajeTransfer.set('');
    this.errorTransfer.set('');

    const destino = this.transferForm.value.destino!;
    const monto = this.transferForm.value.monto!;

    this.api.transferir(destino, monto).subscribe({
      next: (res) => {
        this.mensajeTransfer.set(res?.mensaje ?? 'Transferencia realizada correctamente');
        this.transferForm.reset({ destino: '', monto: 0 });
        this.cargarMovimientos();
      },
      error: (err) => {
        this.errorTransfer.set(err?.error?.error ?? 'No se pudo realizar la transferencia');
      }
    });
  }
}
