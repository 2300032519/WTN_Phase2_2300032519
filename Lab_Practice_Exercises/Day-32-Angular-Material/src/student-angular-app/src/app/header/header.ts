import { Component, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';

@Component({
  selector: 'app-header',
  imports: [MatButtonModule, MatToolbarModule],
  template: `<mat-toolbar><button matButton (click)="menu.emit()">Menu</button><span>Student Management System</span></mat-toolbar>`,
})
export class Header {
  menu = output<void>();
}
