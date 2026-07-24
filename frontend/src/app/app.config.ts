import { APP_INITIALIZER, ApplicationConfig, importProvidersFrom } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { OAuthModule, OAuthStorage } from 'angular-oauth2-oidc';
import { AuthService } from './auth/auth.service';
import { authInterceptor } from './auth/auth.interceptor';

function initializeAuthentication(authService: AuthService): () => Promise<void> {
  return () => authService.initialize();
}

function sessionStorageFactory(): OAuthStorage {
  return sessionStorage;
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideAnimationsAsync(),
    importProvidersFrom(OAuthModule.forRoot()),
    { provide: OAuthStorage, useFactory: sessionStorageFactory },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeAuthentication,
      deps: [AuthService],
      multi: true,
    },
  ]
};
