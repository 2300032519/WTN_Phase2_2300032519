import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig } from '@angular/core';
import { provideRouter, Routes } from '@angular/router';
import { allow, jwtInterceptor } from './auth';
import { Login } from './login';
import { Courses, Dashboard, Marks, Register } from './pages';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'dashboard', component: Dashboard, canActivate: [allow()] },
  { path: 'register', component: Register, canActivate: [allow('ADMIN')] },
  { path: 'courses', component: Courses, canActivate: [allow()] },
  { path: 'marks', component: Marks, canActivate: [allow()] },
  { path: '**', redirectTo: 'login' },
];

export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes), provideHttpClient(withInterceptors([jwtInterceptor]))],
};
