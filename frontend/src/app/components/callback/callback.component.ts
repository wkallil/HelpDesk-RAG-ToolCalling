import { Component, OnInit, inject } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-callback',
  standalone: true,
  imports: [],
  template: `
    <div class="flex items-center justify-center min-h-screen bg-gradient-to-br from-blue-600 to-purple-700">
      <div class="w-96 bg-white rounded-lg shadow-2xl p-8 text-center">
        <h1 class="text-3xl font-bold text-gray-800 mb-2">HelpDesk IA</h1>
        <p class="text-gray-600 mb-8">Processando autenticação...</p>

        <div class="flex justify-center mb-8">
          <div class="animate-spin rounded-full h-16 w-16 border-4 border-blue-200 border-t-blue-600"></div>
        </div>

        <p class="text-gray-700 mb-6">
          {{ message }}
        </p>

        @if (error) {
          <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mt-4">
            {{ error }}
          </div>
          <button
            (click)="redirectToLogin()"
            class="w-full mt-4 bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded-lg transition"
          >
            Voltar para Login
          </button>
        }
      </div>
    </div>
  `,
  styles: []
})
export class CallbackComponent implements OnInit {
  message = 'Validando credenciais...';
  error: string | null = null;
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  ngOnInit(): void {
    this.route.queryParams.subscribe((params) => {
      const code = params['code'];
      const error = params['error'];

      if (error) {
        this.error = `Erro de autenticação: ${error}`;
        this.message = '';
        return;
      }

      if (code) {
        this.exchangeCodeForToken(code);
      } else {
        this.error = 'Nenhum código de autorização recebido';
        this.message = '';
      }
    });
  }

  private exchangeCodeForToken(code: string): void {
    const params = new URLSearchParams({
      grant_type: 'authorization_code',
      client_id: 'helpdesk-frontend',
      code: code,
      redirect_uri: 'http://localhost:4200/callback'
    });

    fetch(this.authService.getTokenEndpoint(), {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      body: params.toString()
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('Falha ao obter token');
        }
        return response.json();
      })
      .then((data) => {
        this.message = 'Autenticação bem-sucedida! Redirecionando...';

        this.authService.setTokens(data.access_token, data.id_token);

        setTimeout(() => {
          if (this.authService.isAuthenticated() && this.authService.hasRole()('ROLE_USER')) {
            this.router.navigate(['/chat']);
          } else {
            this.error = 'Seu usuário não tem acesso ao chat (requer ROLE_USER)';
            this.message = '';
            this.authService.logout();
          }
        }, 1000);
      })
      .catch((err) => {
        this.error = `Erro ao processar autenticação: ${err.message}`;
        this.message = '';
        console.error('Token exchange error:', err);
      });
  }

  redirectToLogin(): void {
    this.authService.redirectToLogin();
  }
}
