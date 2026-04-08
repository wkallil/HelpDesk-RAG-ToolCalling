import { Component, OnInit, signal, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ChatService } from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';

interface ChatMessage {
  id: string;
  text: string;
  isUser: boolean;
  timestamp: Date;
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.css'
})
export class ChatComponent implements OnInit {
  messages = signal<ChatMessage[]>([]);
  messageInput = signal('');
  isLoading = signal(false);
  isLoggingOut = signal(false);
  userName = signal('');

  constructor(
    private chatService: ChatService,
    private authService: AuthService,
    private router: Router
  ) {
    effect(() => {
      const user = this.authService.currentUser();
      if (user) {
        this.userName.set(`${user.given_name} ${user.family_name}`);
      }
    });

    // Monitorar se deslogou
    effect(() => {
      const isAuth = this.authService.isAuthenticated();
      if (!isAuth && !this.isLoggingOut()) {
        console.log('Usuário não autenticado, redirecionando...');
        this.router.navigate(['/login']);
      }
    });
  }

  ngOnInit(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
    }
  }

  sendMessage(): void {
    const message = this.messageInput().trim();
    if (!message) return;

    // Add user message to chat
    this.messages.update(msgs => [...msgs, {
      id: String(Date.now()),
      text: message,
      isUser: true,
      timestamp: new Date()
    }]);

    this.messageInput.set('');
    this.isLoading.set(true);

    // Send to backend
    this.chatService.sendMessage(message).subscribe({
      next: (response) => {
        this.messages.update(msgs => [...msgs, {
          id: String(Date.now()),
          text: response,
          isUser: false,
          timestamp: new Date()
        }]);
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Chat error:', error);
        this.messages.update(msgs => [...msgs, {
          id: String(Date.now()),
          text: 'Erro ao enviar mensagem. Tente novamente.',
          isUser: false,
          timestamp: new Date()
        }]);
        this.isLoading.set(false);
      }
    });
  }

  logout(): void {
    this.isLoggingOut.set(true);
    this.authService.logout();
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }
}
