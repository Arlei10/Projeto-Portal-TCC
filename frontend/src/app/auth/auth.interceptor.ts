import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  let securedRequest = request;
  if (request.url.startsWith(environment.coreApiUrl) && authService.isAuthenticated()) {
    securedRequest = request.clone({
      setHeaders: { Authorization: `Bearer ${authService.getAccessToken()}` },
    });
  }

  return next(securedRequest).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        authService.handleUnauthorized();
      } else if (error.status === 403) {
        void router.navigate(['/forbidden']);
      }
      return throwError(() => error);
    }),
  );
};
