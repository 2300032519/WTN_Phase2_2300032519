import { HttpClient } from '@angular/common/http';
import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';

export interface Field { key: string; label: string; type: 'text' | 'number' | 'email'; }
type Row = Record<string, any>;

// One reusable table + form, used for students, courses and marks
@Component({
  selector: 'app-crud-table',
  imports: [FormsModule],
  template: `
    <h2>{{ title }}</h2>
    <p role="status">{{ message() }}</p>
    <table>
      <tr><th>ID</th>@for (f of fields; track f.key) { <th>{{ f.label }}</th> }<th></th></tr>
      @for (row of rows(); track row[idKey]) {
        <tr>
          <td>{{ row[idKey] }}</td>
          @for (f of fields; track f.key) { <td>{{ row[f.key] }}</td> }
          <td>
            @if (canEdit) { <button (click)="edit(row)">Edit</button> }
            @if (canDelete) { <button (click)="remove(row)">Delete</button> }
          </td>
        </tr>
      }
    </table>
    @if (canAdd || form[idKey]) {
      <form (ngSubmit)="save()">
        <h3>{{ form[idKey] ? 'Edit ' + form[idKey] : 'Add new' }}</h3>
        @for (f of fields; track f.key) {
          <label>{{ f.label }}
            @if (f.type === 'number') { <input type="number" [name]="f.key" [(ngModel)]="form[f.key]" required> }
            @else { <input [name]="f.key" [(ngModel)]="form[f.key]" required> }
          </label>
        }
        <button type="submit">Save</button>
        <button type="button" (click)="form = {}">Clear</button>
      </form>
    }`,
})
export class CrudTable implements OnInit {
  private http = inject(HttpClient);
  @Input() title = '';
  @Input() url = '';
  @Input() idKey = '';
  @Input() fields: Field[] = [];
  @Input() canAdd = false;
  @Input() canEdit = false;
  @Input() canDelete = false;
  rows = signal<Row[]>([]);
  message = signal('');
  form: Row = {};

  ngOnInit() { this.load(); }

  load() {
    this.http.get<Row[]>(this.url).subscribe({ next: r => this.rows.set(r), error: e => this.fail(e) });
  }
  edit(row: Row) { this.form = { ...row }; }
  save() {
    if (this.fields.some(f => (this.form[f.key] ?? '') === '')) {
      this.message.set('Fill in every field');
      return;
    }
    const id = this.form[this.idKey];
    this.run(id ? this.http.put(`${this.url}/${id}`, this.form) : this.http.post(this.url, this.form), 'Saved');
  }
  remove(row: Row) {
    if (confirm('Delete this record?')) this.run(this.http.delete(`${this.url}/${row[this.idKey]}`), 'Deleted');
  }
  private run(request: Observable<unknown>, done: string) {
    request.subscribe({
      next: () => { this.form = {}; this.message.set(done); this.load(); },
      error: e => this.fail(e),
    });
  }
  private fail(e: { status: number }) {
    const text: Record<number, string> = { 400: 'Check the values', 403: 'You are not allowed to do this', 409: 'Duplicate record' };
    this.message.set(text[e.status] ?? `Request failed (status ${e.status})`);
  }
}
