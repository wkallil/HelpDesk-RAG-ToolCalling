import { Injectable } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const roleGuard = (requiredRole: string): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    const isAuth = authService.isAuthenticated();
    const hasRequiredRole = authService.hasRole()(requiredRole);

    console.log('RoleGuard check:', {
      isAuthenticated: isAuth,
      requiredRole,
      hasRole: hasRequiredRole
    });

    if (isAuth && hasRequiredRole) {
      return true;
    }

    router.navigate(['/login']);
    return false;
  };
};
