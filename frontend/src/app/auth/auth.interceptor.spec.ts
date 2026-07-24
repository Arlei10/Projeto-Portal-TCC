import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';
import { HttpClient } from '@angular/common/http';

describe('authInterceptor', () => {
  let httpClient: HttpClient;
  let httpTestingController: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;

  beforeEach(() => {
    authService = jasmine.createSpyObj<AuthService>(
      'AuthService',
      ['isAuthenticated', 'getAccessToken', 'handleUnauthorized'],
    );
    router = jasmine.createSpyObj<Router>('Router', ['navigate']);
    authService.isAuthenticated.and.returnValue(true);
    authService.getAccessToken.and.returnValue('access-token-for-test');

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router },
      ],
    });

    httpClient = TestBed.inject(HttpClient);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTestingController.verify());

  it('sends the Bearer access token to the Core API', () => {
    httpClient.get(`${environment.coreApiUrl}/api/projetos/me`).subscribe();

    const request = httpTestingController.expectOne(`${environment.coreApiUrl}/api/projetos/me`);
    expect(request.request.headers.get('Authorization')).toBe('Bearer access-token-for-test');
    request.flush([]);
  });

  it('does not send the access token to the Identity Server', () => {
    httpClient.get(`${environment.identityIssuer}/.well-known/openid-configuration`).subscribe();

    const request = httpTestingController.expectOne(
      `${environment.identityIssuer}/.well-known/openid-configuration`,
    );
    expect(request.request.headers.has('Authorization')).toBeFalse();
    request.flush({});
  });

  it('clears the local authentication state after a 401 response', () => {
    httpClient.get(`${environment.coreApiUrl}/api/usuarios/me`).subscribe({ error: () => undefined });

    const request = httpTestingController.expectOne(`${environment.coreApiUrl}/api/usuarios/me`);
    request.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(authService.handleUnauthorized).toHaveBeenCalled();
  });

  it('navigates to the forbidden page after a 403 response', () => {
    httpClient.get(`${environment.coreApiUrl}/api/projetos/999`).subscribe({ error: () => undefined });

    const request = httpTestingController.expectOne(`${environment.coreApiUrl}/api/projetos/999`);
    request.flush({}, { status: 403, statusText: 'Forbidden' });

    expect(router.navigate).toHaveBeenCalledWith(['/forbidden']);
  });
});
