import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { StudentApiService } from '../student-api.service';

// Reactive form: the rules are written in the TypeScript class
@Component({
  selector: 'app-reactive-form',
  imports: [ReactiveFormsModule],
  templateUrl: './reactive-form.html',
})
export class ReactiveForm {
  private api = inject(StudentApiService);
  private router = inject(Router);
  form = inject(FormBuilder).nonNullable.group({
    studentName: ['', [Validators.required, Validators.minLength(3), Validators.pattern('[A-Za-z ]+')]],
    department: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    marks: [null as unknown as number, [Validators.required, Validators.min(0), Validators.max(100)]],
  });
  saving = signal(false);
  error = signal('');

  message(name: 'studentName' | 'department' | 'email' | 'marks') {
    const c = this.form.controls[name];
    if (!c.touched || c.valid) return '';
    if (c.hasError('required')) return 'This field is required';
    if (c.hasError('minlength')) return 'At least 3 characters';
    if (c.hasError('pattern')) return 'Letters and spaces only';
    if (c.hasError('email')) return 'Enter a valid email';
    return 'Marks must be 0 to 100';
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.api.addStudent(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/students']),
      error: e => { this.error.set(`Could not save (status ${e.status}).`); this.saving.set(false); },
    });
  }
}
