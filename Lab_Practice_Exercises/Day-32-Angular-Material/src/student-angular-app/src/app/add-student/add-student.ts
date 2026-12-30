import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { StudentApiService } from '../student-api.service';

// Template-driven form: the rules are written in the HTML
@Component({
  selector: 'app-add-student',
  imports: [FormsModule],
  templateUrl: './add-student.html',
})
export class AddStudent {
  private api = inject(StudentApiService);
  private router = inject(Router);
  student = { studentName: '', department: '', email: '', marks: null as number | null };
  saving = signal(false);
  error = signal('');

  save(form: NgForm) {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.api.addStudent({ ...this.student, marks: this.student.marks! }).subscribe({
      next: () => this.router.navigate(['/students']),
      error: e => { this.error.set(`Could not save (status ${e.status}).`); this.saving.set(false); },
    });
  }
}
