import { AuthConfig } from 'angular-oauth2-oidc';
import { environment } from '../../environments/environment';

export const portalAuthConfig: AuthConfig = {
  issuer: environment.identityIssuer,
  clientId: environment.oauthClientId,
  redirectUri: `${window.location.origin}/auth/callback`,
  postLogoutRedirectUri: `${window.location.origin}/`,
  responseType: 'code',
  scope: environment.oauthScope,
  oidc: true,
  disablePKCE: false,
  requireHttps: environment.identityRequireHttps,
  strictDiscoveryDocumentValidation: true,
  showDebugInformation: !environment.production,
  sessionChecksEnabled: false,
  useSilentRefresh: false,
  clearHashAfterLogin: true,
};
