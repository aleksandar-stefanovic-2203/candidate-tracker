import { Routes } from '@angular/router';
import { ApplicationPage } from './pages/application/application-page';
import { ApplicationConfirmationPage } from './pages/application-confirmation/application-confirmation-page';
import { DashboardPage } from './pages/dashboard/dashboard-page';
import { LoginPage } from './pages/login/login-page';
import { applicationConfirmationGuard, employeeDashboardGuard } from './guards/one-time-route.guard';

export const routes: Routes = [
  {
    path: 'login',
    component: LoginPage,
    title: 'Prijava zaposlenih | Manage IT Out',
  },
  {
    path: 'dashboard',
    component: DashboardPage,
    title: 'Dashboard | Manage IT Out',
    canActivate: [employeeDashboardGuard],
  },
  { path: '',
    component: ApplicationPage,
    title: 'Prijava za posao | Manage IT Out' },
  { 
    path: 'application',
    component: ApplicationPage,
    title: 'Prijava za posao | Manage IT Out' },
  {
    path: 'application/confirmation',
    component: ApplicationConfirmationPage,
    title: 'Potvrda prijave',
    canActivate: [applicationConfirmationGuard],
  },
];
