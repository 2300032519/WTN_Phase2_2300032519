import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from './auth';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <h2>Login</h2>
    <form (ngSubmit)="login()">
      <p><label>Username <input name="username" [(ngModel)]="username" required></label></p>
      <p><label>Password <input name="password" type="password" [(ngModel)]="password" required></label></p>
      <button type="submit">Login</button>
      <p role="alert">{{ error() }}</p>
    </form>`,
})
export class Login {
  private auth = inject(Auth);
  private router = inject(Router);
  username = '';
  password = '';
  error = signal('');

  login() {
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: e => this.error.set(e.status === 401 ? 'Wrong username or password' : `Login failed (status ${e.status})`),
    });
  }
}
