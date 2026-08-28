import { Component, OnInit, inject, signal } from '@angular/core';
import { ConsumoApi, Usuario } from '../service/consumo-api';

@Component({
  imports: [],
  selector: 'app-perfil',
  styleUrl: './perfil.css',
  templateUrl: './perfil.html',
})
export class Perfil implements OnInit {

  private api = inject(ConsumoApi);

  usuario = signal<Usuario | null>(null);
  error = signal('');

  ngOnInit(): void {
    this.api.obtenerMiPerfil().subscribe({
      next: data => this.usuario.set(data),
      error: () => this.error.set('No se pudo cargar el perfil')
    });
  }
}
