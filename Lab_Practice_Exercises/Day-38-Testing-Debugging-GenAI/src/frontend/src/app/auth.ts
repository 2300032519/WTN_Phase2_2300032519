import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, tap, throwError } from 'rxjs';

export interface Session { token: string; role: string; }

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  // sessionStorage is cleared when the tab closes
  session = signal<Session | null>(JSON.parse(sessionStorage.getItem('session') ?? 'null'));

  login(username: string, password: string) {
    return this.http.post<Session>('/api/auth/login', { username, password }).pipe(
      tap(s => { sessionStorage.setItem('session', JSON.stringify(s)); this.session.set(s); }));
  }
  logout() {
    sessionStorage.removeItem('session');
    this.session.set(null);
  }
  has(...roles: string[]) {
    return roles.includes(this.session()?.role ?? '');
  }
  studentId(): number | undefined {
    const part = this.session()?.token.split('.')[1];
    return part ? JSON.parse(atob(part.replace(/-/g, '+').replace(/_/g, '/'))).studentId : undefined;
  }
}

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(Auth);
  const router = inject(Router);
  const token = auth.session()?.token;
  if (token && request.url.startsWith('/api/') && request.url !== '/api/auth/login') {
    request = request.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }
  return next(request).pipe(catchError(e => {
    if (e.status === 401 && request.url !== '/api/auth/login') {
      auth.logout();
      router.navigate(['/login']);
    }
    return throwError(() => e);
  }));
};

// Guards only control what the screen shows. The backend enforces the real rules.
export const allow = (...roles: string[]): CanActivateFn => () => {
  const auth = inject(Auth);
  const router = inject(Router);
  if (!auth.session()) return router.parseUrl('/login');
  return !roles.length || auth.has(...roles) || router.parseUrl('/dashboard');
};
