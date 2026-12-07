import { Routes } from '@angular/router';
import { ApplicationPage } from './pages/application/application-page';
import { ApplicationConfirmationPage } from './pages/application-confirmation/application-confirmation-page';
import { ApplicationDetailsPage } from './pages/employee/application-details/application-details-page';
import { EmployeePage } from './pages/employee/main/employee-page';
import { EmployeeDashboardPage } from './pages/employee/dashboard/dashboard-page';
import { JobPositionsPage } from './pages/employee/job-positions/job-positions-page';
import { EmployeeProfilePage } from './pages/employee/profile/profile-page';
import { LoginPage } from './pages/login/login-page';
import { applicationConfirmationGuard, employeePageGuard } from './guards/one-time-route.guard';

export const routes: Routes = [
  {
    path: 'login',
    component: LoginPage,
    title: 'Prijava zaposlenih | Manage IT Out',
  },
  {
    path: 'employee',
    component: EmployeePage,
    title: 'Zaposleni | Manage IT Out',
    canActivateChild: [employeePageGuard],
    children: [
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'dashboard',
      },
      {
        path: 'dashboard',
        component: EmployeeDashboardPage,
        title: 'Prijave | Manage IT Out',
      },
      {
        path: 'dashboard/application-details/:id',
        component: ApplicationDetailsPage,
        title: 'Detalji prijave | Manage IT Out',
      },
      {
        path: 'positions',
        component: JobPositionsPage,
        title: 'Pozicije | Manage IT Out',
      },
      {
        path: 'profile',
        component: EmployeeProfilePage,
        title: 'Profil | Manage IT Out',
      },
    ],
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
    title: 'Potvrda prijave | Manage IT Out',
    canActivate: [applicationConfirmationGuard],
  },
];
