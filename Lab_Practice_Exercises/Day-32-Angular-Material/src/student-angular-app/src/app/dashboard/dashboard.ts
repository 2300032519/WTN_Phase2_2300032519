import { Component, OnInit, ViewChild, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { Observable } from 'rxjs';
import { StudentApiService } from '../student-api.service';
import { StudentDialog } from '../student-dialog/student-dialog';
import { Student } from '../student.service';

@Component({
  selector: 'app-dashboard',
  imports: [MatButtonModule, MatFormFieldModule, MatInputModule, MatPaginatorModule, MatSortModule, MatTableModule],
  templateUrl: './dashboard.html',
  styles: `table { width: 100%; }`,
})
export class Dashboard implements OnInit {
  private api = inject(StudentApiService);
  private dialog = inject(MatDialog);
  columns = ['studentId', 'studentName', 'department', 'email', 'marks', 'actions'];
  data = new MatTableDataSource<Student>();
  message = signal('');

  @ViewChild(MatPaginator, { static: true }) set paginator(p: MatPaginator) { this.data.paginator = p; }
  @ViewChild(MatSort, { static: true }) set sort(s: MatSort) { this.data.sort = s; }

  ngOnInit() { this.load(); }

  load() {
    this.message.set('Loading...');
    this.api.getStudents().subscribe({
      next: list => { this.data.data = list; this.message.set(''); },
      error: e => this.message.set(`Could not load students (status ${e.status}).`),
    });
  }

  filter(event: Event) {
    this.data.filter = (event.target as HTMLInputElement).value.trim().toLowerCase();
  }

  edit(student: Student | null) {
    this.dialog.open(StudentDialog, { data: student, width: '24rem' }).afterClosed().subscribe(value => {
      if (!value) return;
      this.run(student
        ? this.api.updateStudent({ ...value, studentId: student.studentId })
        : this.api.addStudent(value));
    });
  }

  remove(student: Student) {
    if (confirm(`Delete ${student.studentName}?`)) this.run(this.api.deleteStudent(student.studentId));
  }

  private run(request: Observable<unknown>) {
    request.subscribe({
      next: () => this.load(),
      error: (e: { status: number }) => this.message.set(`Request failed (status ${e.status}).`),
    });
  }
}
