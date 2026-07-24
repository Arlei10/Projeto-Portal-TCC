const coreApiUrl = 'http://localhost:8080';

export const environment = {
  production: false,
  coreApiUrl,
  identityIssuer: 'http://localhost:9000',
  oauthClientId: 'portal-tcc-angular',
  oauthScope: 'openid profile projects.read',
  identityRequireHttps: false,
  projectsMeInfoURL: `${coreApiUrl}/api/projetos/me/info`,
  perfilURL: `${coreApiUrl}/api/usuarios/me`,
  tarefasURL: `${coreApiUrl}/api/tarefa`,
  documentosUrl: `${coreApiUrl}/documentos`,
  mensagensURL: `${coreApiUrl}/api/notificacoes`,
};
