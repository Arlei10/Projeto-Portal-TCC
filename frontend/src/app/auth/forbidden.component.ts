import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main class="min-h-screen flex items-center justify-center bg-slate-100">
      <section class="rounded-lg bg-white p-8 shadow-md text-center">
        <h1 class="text-2xl font-semibold text-red-700">Acesso não autorizado</h1>
        <p class="mt-3">Sua identidade foi reconhecida, mas não possui permissão para este recurso.</p>
        <a routerLink="/home" class="mt-5 inline-block text-green-700 underline">Voltar ao Portal TCC</a>
      </section>
    </main>
  `,
})
export class ForbiddenComponent {}
