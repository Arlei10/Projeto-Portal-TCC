import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { filter } from 'rxjs';
import { OAuthEvent, OAuthService } from 'angular-oauth2-oidc';
import { portalAuthConfig } from './auth.config';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private initialization?: Promise<void>;
  private initializationFailed = false;

  constructor(
    private readonly oauthService: OAuthService,
    private readonly router: Router,
  ) {
    this.oauthService.configure(portalAuthConfig);
    this.oauthService.events
      .pipe(filter((event: OAuthEvent) => event.type === 'token_expires'))
      .subscribe(() => this.handleUnauthorized());
  }

  initialize(): Promise<void> {
    if (!this.initialization) {
      this.initialization = this.oauthService
        .loadDiscoveryDocumentAndTryLogin()
        .then(() => {
          this.initializationFailed = false;
        })
        .catch(() => {
          this.initializationFailed = true;
        });
    }
    return this.initialization;
  }

  async login(returnUrl = '/home'): Promise<void> {
    await this.initialize();
    if (this.initializationFailed) {
      return;
    }
    this.oauthService.initCodeFlow(returnUrl);
  }

  logout(): void {
    this.clearAcademicSession();
    this.oauthService.logOut();
  }

  isAuthenticated(): boolean {
    return this.oauthService.hasValidAccessToken() && this.oauthService.hasValidIdToken();
  }

  getAccessToken(): string {
    return this.oauthService.getAccessToken();
  }

  hasInitializationFailed(): boolean {
    return this.initializationFailed;
  }

  handleUnauthorized(): void {
    this.clearAcademicSession();
    this.oauthService.logOut(true);
    void this.router.navigate(['/login'], { queryParams: { session: 'expired' } });
  }

  private clearAcademicSession(): void {
    sessionStorage.removeItem('academicUser');
    sessionStorage.removeItem('idUsuario');
    sessionStorage.removeItem('email');
    sessionStorage.removeItem('infoProjeto');
  }
}
