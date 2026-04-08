import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { AuthService } from './auth.service';

interface ChatRequest {
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8081/api/user/chat';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  sendMessage(message: string): Observable<string> {
    const token = this.authService.getToken();

    if (!token) {
      return throwError(() => new Error('Token de autenticação não encontrado.'));
    }

    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });

    const body: ChatRequest = { message };

    return this.http.post(this.apiUrl, body, { headers, responseType: 'text' });
  }
}
