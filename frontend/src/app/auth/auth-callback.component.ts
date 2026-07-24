import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Usuario } from '../model/Usuario';
import { PerfilService } from '../services/Requisicoes/perfil.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-auth-callback',
  standalone: true,
  imports: [CommonModule],
  template: `
    <main class="min-h-screen flex items-center justify-center bg-slate-100">
      <section class="rounded-lg bg-white p-8 shadow-md text-center">
        <p *ngIf="!errorMessage">Concluindo a autenticação...</p>
        <p *ngIf="errorMessage" class="text-red-700">{{ errorMessage }}</p>
      </section>
    </main>
  `,
})
export class AuthCallbackComponent implements OnInit {
  errorMessage: string | null = null;

  constructor(
    private readonly authService: AuthService,
    private readonly perfilService: PerfilService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    if (!this.authService.isAuthenticated()) {
      this.errorMessage = 'Não foi possível concluir a autenticação.';
      return;
    }

    this.perfilService.getDadosUsuario().subscribe({
      next: (usuario) => this.finishLogin(usuario),
      error: () => {
        this.errorMessage = 'A identidade não está associada a um usuário acadêmico válido.';
      },
    });
  }

  private finishLogin(usuario: Usuario): void {
    sessionStorage.setItem('academicUser', JSON.stringify(usuario));
    sessionStorage.setItem('idUsuario', usuario.id.toString());
    sessionStorage.setItem('email', usuario.email);

    const dashboard = usuario.tipoUsuario === 'ORIENTADOR'
      ? 'dashboardOrientador'
      : 'dashboardOrientando';
    void this.router.navigate(['/home', { outlets: { dashboard: [dashboard] } }]);
  }
}
