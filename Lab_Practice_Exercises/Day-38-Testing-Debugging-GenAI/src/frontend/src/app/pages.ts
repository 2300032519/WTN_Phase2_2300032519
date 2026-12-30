import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { switchMap } from 'rxjs';
import { Auth } from './auth';
import { CrudTable, Field } from './crud-table';

const STUDENT: Field[] = [
  { key: 'studentName', label: 'Name', type: 'text' },
  { key: 'department', label: 'Department', type: 'text' },
  { key: 'email', label: 'Email', type: 'email' },
];

@Component({
  selector: 'app-dashboard',
  imports: [CrudTable],
  template: `
    @if (auth.has('STUDENT')) {
      <h2>My Dashboard</h2>
      @if (me(); as s) { <p>{{ s.studentName }}, {{ s.department }}, {{ s.email }}</p> }
      <p>{{ error() }}</p>
    } @else {
      <app-crud-table title="Student Dashboard" url="/api/students" idKey="studentId" [fields]="fields"
        [canEdit]="auth.has('ADMIN')" [canDelete]="auth.has('ADMIN')" />
    }`,
})
export class Dashboard {
  auth = inject(Auth);
  fields = STUDENT;
  me = signal<any>(null);
  error = signal('');

  constructor() {
    if (this.auth.has('STUDENT')) {
      inject(HttpClient).get(`/api/students/${this.auth.studentId()}`).subscribe({
        next: s => this.me.set(s), error: () => this.error.set('Could not load your details'),
      });
    }
  }
}

@Component({
  selector: 'app-register',
  imports: [FormsModule],
  template: `
    <h2>Student Registration</h2>
    <form #f="ngForm" (ngSubmit)="save()">
      <p><label>Name <input name="studentName" [(ngModel)]="student.studentName" required></label></p>
      <p><label>Department <input name="department" [(ngModel)]="student.department" required></label></p>
      <p><label>Email <input type="email" name="email" [(ngModel)]="student.email" required email></label></p>
      <p><label>Login username <input name="username" [(ngModel)]="username" required></label></p>
      <p><label>Login password <input type="password" name="password" [(ngModel)]="password" required minlength="6"></label></p>
      <button type="submit" [disabled]="f.invalid">Register</button>
      <p role="status">{{ message() }}</p>
    </form>`,
})
export class Register {
  private http = inject(HttpClient);
  student = { studentName: '', department: '', email: '' };
  username = '';
  password = '';
  message = signal('');

  // Creates the student, then the login account linked to it
  save() {
    this.http.post<{ studentId: number }>('/api/students', this.student).pipe(
      switchMap(s => this.http.post('/api/auth/register',
        { username: this.username, password: this.password, role: 'STUDENT', studentId: s.studentId })),
    ).subscribe({
      next: () => this.message.set('Student registered'),
      error: e => this.message.set(e.status === 409 ? 'Email or username already exists' : `Failed (status ${e.status})`),
    });
  }
}

@Component({
  selector: 'app-courses',
  imports: [CrudTable],
  template: `<app-crud-table title="Course Management" url="/api/courses" idKey="courseId" [fields]="fields"
    [canAdd]="admin" [canEdit]="admin" [canDelete]="admin" />`,
})
export class Courses {
  admin = inject(Auth).has('ADMIN');
  fields: Field[] = [
    { key: 'courseCode', label: 'Code', type: 'text' },
    { key: 'courseName', label: 'Name', type: 'text' },
    { key: 'credits', label: 'Credits', type: 'number' },
  ];
}

@Component({
  selector: 'app-marks',
  imports: [CrudTable],
  template: `<app-crud-table title="Marks Management" [url]="url" idKey="markId" [fields]="fields"
    [canAdd]="staff" [canEdit]="staff" [canDelete]="admin" />`,
})
export class Marks {
  private auth = inject(Auth);
  staff = this.auth.has('ADMIN', 'FACULTY');
  admin = this.auth.has('ADMIN');
  url = this.staff ? '/api/marks' : `/api/marks/student/${this.auth.studentId()}`;
  fields: Field[] = [
    { key: 'studentId', label: 'Student ID', type: 'number' },
    { key: 'courseId', label: 'Course ID', type: 'number' },
    { key: 'score', label: 'Score', type: 'number' },
  ];
}
