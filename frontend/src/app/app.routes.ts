import { Routes } from '@angular/router';
import { ApplicationPage } from './pages/application/application-page';
import { ApplicationConfirmationPage } from './pages/application-confirmation/application-confirmation-page';
import { EmployeePage } from './pages/employee/main/employee-page';
import { EmployeeDashboardPage } from './pages/employee/dashboard/dashboard-page';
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
    title: 'Employee | Manage IT Out',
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
        title: 'Dashboard | Manage IT Out',
      },
      {
        path: 'profile',
        component: EmployeeProfilePage,
        title: 'Profile | Manage IT Out',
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
    title: 'Potvrda prijave',
    canActivate: [applicationConfirmationGuard],
  },
];
