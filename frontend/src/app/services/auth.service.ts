import { Injectable } from '@angular/core';
import { signal, computed } from '@angular/core';

export interface KeycloakToken {
  preferred_username: string;
  sub: string;
  email: string;
  given_name: string;
  family_name: string;
  roles: string[];
  exp: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly keycloakUrl = 'http://localhost:8080';
  private readonly realm = 'helpdesk';
  private readonly clientId = 'helpdesk-frontend';
  private readonly callbackUri = 'http://localhost:4200/callback';
  private readonly loginReturnUri = 'http://localhost:4200/login';
  private readonly accessTokenStorageKey = 'keycloak_token';
  private readonly idTokenStorageKey = 'keycloak_id_token';

  private token = signal<string | null>(localStorage.getItem(this.accessTokenStorageKey));
  private idToken = signal<string | null>(localStorage.getItem(this.idTokenStorageKey));

  isAuthenticated = computed(() => {
    const t = this.token();
    if (!t) return false;
    try {
      const decoded = this.parseToken(t);
      return decoded.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  });

  currentUser = computed(() => {
    const t = this.token();
    if (!t) return null;
    try {
      return this.parseToken(t);
    } catch {
      return null;
    }
  });

  hasRole = computed(() => {
    return (role: string) => {
      const user = this.currentUser();
      return user?.roles.includes(role) ?? false;
    };
  });

  getToken(): string | null {
    return this.token();
  }

  getTokenEndpoint(): string {
    return `${this.keycloakUrl}/realms/${this.realm}/protocol/openid-connect/token`;
  }

  setToken(token: string): void {
    this.setTokens(token);
  }

  setTokens(accessToken: string, idToken?: string): void {
    localStorage.setItem(this.accessTokenStorageKey, accessToken);
    this.token.set(accessToken);

    if (idToken) {
      localStorage.setItem(this.idTokenStorageKey, idToken);
      this.idToken.set(idToken);
      return;
    }

    localStorage.removeItem(this.idTokenStorageKey);
    this.idToken.set(null);
  }

  redirectToLogin(): void {
    window.location.assign(this.buildAuthorizationUrl());
  }

  logout(): void {
    const logoutUrl = this.buildLogoutUrl();

    this.clearSession();
    window.location.assign(logoutUrl);
  }

  private clearSession(): void {
    localStorage.removeItem(this.accessTokenStorageKey);
    localStorage.removeItem(this.idTokenStorageKey);
    this.token.set(null);
    this.idToken.set(null);
  }

  private buildAuthorizationUrl(): string {
    const authEndpoint = `${this.keycloakUrl}/realms/${this.realm}/protocol/openid-connect/auth`;
    const params = new URLSearchParams({
      client_id: this.clientId,
      redirect_uri: this.callbackUri,
      response_type: 'code',
      scope: 'openid profile email'
    });

    return `${authEndpoint}?${params.toString()}`;
  }

  private buildLogoutUrl(): string {
    const logoutEndpoint = `${this.keycloakUrl}/realms/${this.realm}/protocol/openid-connect/logout`;
    const params = new URLSearchParams({
      client_id: this.clientId,
      post_logout_redirect_uri: this.loginReturnUri
    });

    const idToken = this.idToken();
    if (idToken) {
      params.set('id_token_hint', idToken);
    }

    return `${logoutEndpoint}?${params.toString()}`;
  }

  private parseToken(token: string): KeycloakToken {
    const parts = token.split('.');
    if (parts.length !== 3) {
      throw new Error('Invalid token');
    }
    const decoded = JSON.parse(atob(parts[1]));
    return decoded;
  }
}

