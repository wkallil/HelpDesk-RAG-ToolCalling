# Chat Protegido com Keycloak - HelpDesk IA

Um diretório (página) de chat protegido por autenticação Keycloak usando **OAuth 2.0 Authorization Code Flow**, acessível apenas para usuários com a role `ROLE_USER`.

## Estrutura do Projeto

```
src/app/
├── services/
│   ├── auth.service.ts          # Serviço de autenticação
│   └── chat.service.ts          # Serviço para comunicação com API de chat
├── guards/
│   └── role.guard.ts            # Guard para proteger rotas por role
└── components/
    ├── login/                   # Redireciona para Keycloak
    │   ├── login.component.ts
    │   ├── login.component.html
    │   └── login.component.css
    ├── callback/                # Processa retorno do Keycloak
    │   └── callback.component.ts
    └── chat/                    # Componente de chat
        ├── chat.component.ts
        ├── chat.component.html
        └── chat.component.css
```

## Fluxo de Autenticação OAuth 2.0

```
┌─────────────┐
│   Angular   │
│ App (4200)  │
└──────┬──────┘
       │ 1. Acessa /login
       │
       ├────────────────────────────────────┐
       │                                    │
       v                                    │
┌──────────────┐                           │
│LoginComponent│                           │
└──────┬───────┘                           │
       │ 2. Redireciona para Keycloak      │
       │                                    │
       v                                    │
┌────────────────────────────────┐         │
│ Keycloak (8080/customLogin)    │         │
│ - Login Personalizado          │         │
│ - Formulário customizado      │         │
└────────────┬───────────────────┘         │
             │ 3. Retorna com code         │
             │                            │
             v                            │
       http://localhost:4200/callback      │
       ?code=XXX&session_state=YYY         │
             │                            │
             v                            │
       ┌──────────────────┐                │
       │CallbackComponent │                │
       └────────┬─────────┘                │
                │ 4. Troca code por token │
                │                        │
                └────────────────────────┘
                       │
                       v
              ┌──────────────────┐
              │  /api/user/chat  │
              │  (com token)     │
              └──────────────────┘
                       │
                       v
              ┌──────────────┐
              │ ChatComponent│
              └──────────────┘
```

### Passo a Passo

1. **Login**: Usuário acessa `/login`
2. **Redirecionamento**: LoginComponent redireciona para a página personalizada do Keycloak
3. **Autenticação**: Usuário faz login no formulário customizado (customLogin)
4. **Callback**: Keycloak redireciona para `/callback` com código de autorização
5. **Token Exchange**: CallbackComponent troca o código por um access_token
6. **Validação**: Token é validado e role é verificada
7. **Acesso**: Usuário é redirecionado para `/chat` se tiver ROLE_USER

## Endpoints

### Keycloak Auth
- **Endpoint**: `http://localhost:8080/auth/realms/helpdesk/protocol/openid-connect/auth`
- **Parâmetros**:
  - `client_id`: helpdesk-frontend
  - `redirect_uri`: http://localhost:4200/callback
  - `response_type`: code
  - `scope`: openid profile email

### Keycloak Token Exchange
- **URL**: `http://localhost:8080/auth/realms/helpdesk/protocol/openid-connect/token`
- **Método**: POST
- **Body**:
  ```json
  {
    "grant_type": "authorization_code",
    "client_id": "helpdesk-frontend",
    "code": "codigo_recebido_do_keycloak",
    "redirect_uri": "http://localhost:4200/callback"
  }
  ```
- **Response**:
  ```json
  {
    "access_token": "jwt_token",
    "expires_in": 300,
    "refresh_expires_in": 1800,
    "token_type": "Bearer",
    "id_token": "id_token_jwt"
  }
  ```

### Chat API
- **URL**: `http://localhost:8081/api/user/chat`
- **Método**: POST
- **Autenticação**: `Authorization: Bearer {access_token}`
- **Body**:
  ```json
  {
    "message": "sua mensagem aqui"
  }
  ```
- **Response**: String (texto da resposta)

## Como Usar

### 1. Instalação
```bash
npm install
```

### 2. Iniciar o servidor de desenvolvimento
```bash
npm start
# ou
ng serve
```

Acesse http://localhost:4200

### 3. Fluxo de Login
1. Você será redirecionado automaticamente para a página de login personalizada do Keycloak
2. Digite suas credenciais (ver tabela abaixo)
3. Após autenticação bem-sucedida, você será redirecionado para a página de chat

### 4. Usar o Chat
- Digite sua mensagem na caixa de input
- Pressione Enter ou clique em "Enviar"
- Aguarde a resposta da IA
- Clique em "Logout" para fazer logout

## Credenciais de Teste (no Keycloak)

De acordo com o `helpdesk-realm.json`:

| Usuário | Senha | Role |
|---------|-------|------|
| user1 | user123 | ROLE_USER |
| support1 | support123 | ROLE_SUPPORT |
| admin1 | admin123 | ROLE_ADMIN |

**Nota**: Apenas usuários com `ROLE_USER` ou roles superiores conseguem acessar a página de chat.

## Configuração do Keycloak

Para que o fluxo OAuth funcione corretamente:

1. **Realm**: helpdesk
2. **Client ID**: helpdesk-frontend
3. **Public Client**: true (enable Direct Access Grants para testes)
4. **Redirect URIs**:
   - http://localhost:4200/callback
   - http://localhost:4200/*
5. **Web Origins**:
   - http://localhost:4200

## Tecnologias Utilizadas

- **Angular 21**: Framework frontend moderno com standalone components
- **Tailwind CSS**: Estilização utilitária
- **TypeScript**: Linguagem tipada
- **RxJS**: Programação reativa
- **OAuth 2.0**: Protocolo de autenticação seguro

## Arquitetura

### AuthService
- Gerencia o token JWT no localStorage
- Valida a expiração do token
- Decodifica o JWT para extrair informações do usuário
- Verifica roles do usuário

### ChatService
- Comunica com o backend via HTTP
- Envia mensagens com autorização Bearer token
- Retorna respostas de texto da IA

### RoleGuard
- Protege rotas que requerem certas roles
- Redireciona para login se não autorizado

### CallbackComponent
- Processa o retorno do Keycloak
- Troca o código de autorização por um access_token
- Valida o token recebido
- Redireciona para chat se autenticado com sucesso

## Notas de Segurança

⚠️ **IMPORTANTE**:
- O Client ID `helpdesk-frontend` é **público** (não contém secrets)
- Em produção, use HTTPS em vez de HTTP
- O localStorage é seguro para armazenar tokens, mas considere usar sessionStorage para maior segurança
- Sempre valide o token no backend antes de processar requisições
- Use CORS configurado corretamente

## Próximos Passos (Opcionais)

1. **Implementar Refresh Token**: Auto-renovar token expirado
2. **Histórico de Chat**: Persisitr mensagens no backend
3. **Upload de Arquivos**: Permitir envio de documentos
4. **Indicadores de Digitação**: Mostrar quando a IA está gerando resposta
5. **Temas**: Dark mode, light mode
6. **Responsividade**: Melhorar experiência em mobile
7. **State Management**: Implementar NgRx ou Akita para gerenciar estado global
8. **Logging**: Adicionar logging estruturado com logs de auditoria

## Resolução de Problemas

### Erro: "Code exchange failed"
- Verifique se o `redirect_uri` está correto
- Confirme que o Client ID está correto no Keycloak
- Verifique se o Keycloak está acessível em http://localhost:8080

### Erro: "Token inválido ou sem permissão ROLE_USER"
- Verifique se o usuário tem a role `ROLE_USER` atribuída no Keycloak
- Confirme que o protocolMapper de roles está configurado corretamente

### Erro: "CORS error"
- Verifique a configuração de Web Origins no Client do Keycloak
- Certifique-se de que o backend está enviando os headers CORS corretos

