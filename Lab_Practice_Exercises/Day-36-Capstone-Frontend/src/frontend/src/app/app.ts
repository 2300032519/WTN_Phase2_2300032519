import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { Auth } from './auth';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  template: `
    <header>
      <h1>Student Management System</h1>
      @if (auth.session(); as s) {
        <nav>
          <a routerLink="/dashboard">Dashboard</a>
          @if (auth.has('ADMIN')) { <a routerLink="/register">Register Student</a> }
          <a routerLink="/courses">Courses</a>
          <a routerLink="/marks">Marks</a>
          <span>{{ s.role }}</span> <button (click)="logout()">Logout</button>
        </nav>
      }
    </header>
    <main><router-outlet /></main>`,
})
export class App {
  auth = inject(Auth);
  private router = inject(Router);
  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
