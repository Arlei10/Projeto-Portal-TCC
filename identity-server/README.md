# Portal TCC Identity Server

Aplicação separada responsável por autenticação e identidade com OpenID Connect e por autorização com OAuth 2.0. A Core API não compartilha senhas nem a chave privada deste servidor.

## Decisões do recorte

- Spring Boot 3.3.5 e Spring Authorization Server 1.3.3, versão gerenciada pelo Spring Boot.
- Cliente Angular público, sem `client_secret`.
- Authorization Code com PKCE S256 obrigatório.
- Escopos `openid`, `profile` e `projects.read`.
- Access token JWT com audiência `portal-tcc-core-api` e validade de dez minutos.
- `sub` estável e independente do identificador interno da Core API.
- Senhas armazenadas somente neste servidor, codificadas com BCrypt.
- Chave RSA persistente em PKCS12 externo ao Git; somente a chave pública é publicada pelo JWKS.
- Sessão e CSRF são mantidos nas páginas de login. CORS aceita somente a origem Angular configurada.

O cliente público não recebe refresh token. Ao expirar a sessão autorizada, o frontend deverá iniciar novamente o fluxo OIDC, sem tentar guardar uma credencial permanente no navegador.

## Preparação local

Crie um banco PostgreSQL separado:

```sql
CREATE DATABASE "PPT_IDENTITY";
```

Defina uma senha forte em `IDENTITY_KEYSTORE_PASSWORD` no ambiente e gere o keystore fora do repositório. O parâmetro `-storepass:env` evita colocar a senha diretamente na linha de comando:

```powershell
keytool -genkeypair -alias portal-tcc -keyalg RSA -keysize 2048 -sigalg SHA256withRSA -validity 3650 -dname "CN=Portal TCC Identity Server" -storetype PKCS12 -keystore C:\caminho-seguro\portal-tcc-identity.p12 -storepass:env IDENTITY_KEYSTORE_PASSWORD
```

Configure as variáveis listadas em [`.env.example`](../.env.example). Para criar as três identidades acadêmicas de demonstração, habilite `IDENTITY_BOOTSTRAP_ENABLED` e informe as três senhas por variáveis de ambiente. Os valores não devem ser incluídos em arquivos versionados.

## Execução e testes

Dentro desta pasta:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Metadados OIDC: `http://localhost:9000/.well-known/openid-configuration`.

JWKS público: `http://localhost:9000/oauth2/jwks`.
