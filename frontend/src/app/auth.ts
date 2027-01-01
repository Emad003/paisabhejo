import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);

  login(email: string, password: string, captchaId: string, captcha: string) {
    return this.http
      .post<{ accessToken: string }>('/api/auth/login', { email, password, captchaId, captcha })
      .pipe(tap(res => sessionStorage.setItem('token', res.accessToken)));
  }

  register(email: string, password: string, captchaId: string, captcha: string) {
    return this.http.post('/api/auth/register', { email, password, captchaId, captcha });
  }
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const isPublic = ['/api/auth/login', '/api/auth/register', '/api/auth/captcha'].includes(req.url);
  const token = sessionStorage.getItem('token');

  if (!token || isPublic) {
    return next(req);
  }
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};

export function homeUrl(): string {
  const token = sessionStorage.getItem('token');
  if (!token) return '/login';
  const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
  return payload.role === 'ADMIN' ? '/admin' : '/dashboard';
}