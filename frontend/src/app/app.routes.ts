import { Routes } from '@angular/router';
import { MensagensComponent } from './pages/mensagens/mensagens.component';
import { DocumentosEFormulariosComponent } from './pages/documentos-e-formularios/documentos-e-formularios.component';
import { AgendaComponent } from './pages/agenda/agenda.component';
import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { DashboardOrientadorComponent } from './pages/dashboard-orientador/dashboard-orientador.component';
import { DashboardOrientandoComponent } from './pages/dashboard-orientando/dashboard-orientando.component';
import { GestaoProjetoComponent } from './pages/gestao-projeto/gestao-projeto.component';
import { BancoDocumentosComponent } from './pages/banco-documentos/banco-documentos.component';
import { QuadroTarefasComponent } from './pages/quadro-tarefas/quadro-tarefas.component';
import { AuthCallbackComponent } from './auth/auth-callback.component';
import { ForbiddenComponent } from './auth/forbidden.component';
import { authGuard } from './auth/auth.guard';

export const routes: Routes = [
    { path: '', redirectTo: '/login', pathMatch: 'full' },
    {
      path: 'home',
      component: HomeComponent,
      canActivate: [authGuard],
      children: [
        { path: 'dashboardOrientador', component: DashboardOrientadorComponent, outlet: 'dashboard' },
        { path: 'dashboardOrientando', component: DashboardOrientandoComponent, outlet: 'dashboard' },
        {path: 'gestaoProjeto', component: GestaoProjetoComponent, outlet: 'dashboard'},
        { path: 'agenda', component: AgendaComponent, outlet: 'dashboard' },
        { path: 'documentos-formularios', component: DocumentosEFormulariosComponent, outlet: 'dashboard' },
        { path: 'mensagens', component: MensagensComponent, outlet: 'dashboard' },
      ]
    },
    { path: 'login', component: LoginComponent },
    { path: 'auth/callback', component: AuthCallbackComponent },
    { path: 'forbidden', component: ForbiddenComponent },
    { path: '**', redirectTo: '/login' },
  ];
