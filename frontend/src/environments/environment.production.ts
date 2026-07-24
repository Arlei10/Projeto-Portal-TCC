// Substitua os domínios reservados abaixo pelos endereços HTTPS do ambiente implantado.
const coreApiUrl = 'https://api.portal-tcc.example.invalid';

export const environment = {
  production: true,
  coreApiUrl,
  identityIssuer: 'https://identity.portal-tcc.example.invalid',
  oauthClientId: 'portal-tcc-angular',
  oauthScope: 'openid profile projects.read',
  identityRequireHttps: true,
  projectsMeInfoURL: `${coreApiUrl}/api/projetos/me/info`,
  perfilURL: `${coreApiUrl}/api/usuarios/me`,
  tarefasURL: `${coreApiUrl}/api/tarefa`,
  documentosUrl: `${coreApiUrl}/documentos`,
  mensagensURL: `${coreApiUrl}/api/notificacoes`,
};
