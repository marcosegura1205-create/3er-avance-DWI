import { Component, inject, Input } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export class Sidebar {
  private authService = inject(AuthService);
  private router = inject(Router);

  @Input() open = false;

  menuItems = [
    { path: '/dashboard', icon: '', label: 'Dashboard' },
    { path: '/citas', icon: '', label: 'Citas' },
    { path: '/pacientes', icon: '', label: 'Pacientes' },
    { path: '/medicos', icon: '', label: 'Médicos' },
  ];

  getUser() {
    return this.authService.getUser();
  }

  getUserInitials(): string {
    const username = this.getUser()?.username;
    if (!username) return '?';
    return username.charAt(0).toUpperCase();
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}