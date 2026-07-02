import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CitaService } from '../../../core/services/cita';
import { Cita } from '../../../models/cita.model';
import { Header } from '../../layout/header/header';
import { CommonModule } from '@angular/common';

// SweetAlert2 global
declare const Swal: any;

@Component({
  selector: 'app-citas-list',
  standalone: true,
  imports: [CommonModule, RouterLink, Header],
  templateUrl: './citas-list.html',
  styleUrl: './citas-list.scss',
})
export class CitasList implements OnInit {
  private citaService = inject(CitaService);

  citas: Cita[] = [];
  loading = true;
  error = '';

  ngOnInit() {
    this.loadCitas();
  }

  loadCitas() {
    this.citaService.listar().subscribe({
      next: (data) => {
        this.citas = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Error al cargar citas';
        this.loading = false;
      },
    });
  }

  cancelar(id: number) {
    Swal.fire({
      title: '¿Está seguro?',
      text: 'La cita será cancelada',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, cancelar',
      cancelButtonText: 'No',
      background: '#1c2333',
      color: '#e6edf3',
      confirmButtonColor: '#f85149',
      cancelButtonColor: '#6e7681'
    }).then((result: any) => {
      if (result.isConfirmed) {
        this.citaService.cancelar(id).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Cita Cancelada',
              text: 'La cita ha sido cancelada',
              background: '#1c2333',
              color: '#e6edf3',
              confirmButtonColor: '#3fb950'
            });
            this.loadCitas();
          },
          error: (err) => {
            const mensaje = err.error?.error || 'Error al cancelar cita';
            Swal.fire({
              icon: 'error',
              title: 'Error',
              text: mensaje,
              background: '#1c2333',
              color: '#e6edf3',
              confirmButtonColor: '#f85149'
            });
          },
        });
      }
    });
  }

  eliminar(id: number) {
    Swal.fire({
      title: '¿Está seguro?',
      text: 'La cita será eliminada permanentemente',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'No',
      background: '#1c2333',
      color: '#e6edf3',
      confirmButtonColor: '#f85149',
      cancelButtonColor: '#6e7681'
    }).then((result: any) => {
      if (result.isConfirmed) {
        this.citaService.eliminar(id).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Eliminado',
              text: 'La cita ha sido eliminada',
              background: '#1c2333',
              color: '#e6edf3',
              confirmButtonColor: '#3fb950'
            });
            this.citas = this.citas.filter((c) => c.id !== id);
          },
          error: (err) => {
            const mensaje = err.error?.error || 'Error al eliminar cita';
            Swal.fire({
              icon: 'error',
              title: 'Error',
              text: mensaje,
              background: '#1c2333',
              color: '#e6edf3',
              confirmButtonColor: '#f85149'
            });
          },
        });
      }
    });
  }

  getEstadoClass(estado: string): string {
    switch (estado) {
      case 'PENDIENTE':
        return 'status-pending';
      case 'CONFIRMADA':
        return 'status-confirmed';
      case 'CANCELADA':
        return 'status-cancelled';
      case 'COMPLETADA':
        return 'status-completed';
      default:
        return '';
    }
  }
}