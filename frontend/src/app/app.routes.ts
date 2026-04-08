import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { ChatComponent } from './components/chat/chat.component';
import { CallbackComponent } from './components/callback/callback.component';
import { roleGuard } from './guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'callback', component: CallbackComponent },
  {
    path: 'chat',
    component: ChatComponent,
    canActivate: [roleGuard('ROLE_USER')]
  },
  { path: '**', redirectTo: '/login' }
];
