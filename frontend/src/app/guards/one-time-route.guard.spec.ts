import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router, RouterOutlet } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { OneTimeRouteAccess } from '../services/one-time-route-access';
import { applicationConfirmationGuard, employeePageGuard } from './one-time-route.guard';

@Component({
  standalone: true,
  template: 'Application',
})
class ApplicationTestPage {}

@Component({
  standalone: true,
  template: 'Login',
})
class LoginTestPage {}

@Component({
  standalone: true,
  template: 'Confirmation',
})
class ConfirmationTestPage {}

@Component({
  standalone: true,
  imports: [RouterOutlet],
  template: '<router-outlet />',
})
class EmployeeShellTestPage {}

@Component({
  standalone: true,
  template: 'Dashboard',
})
class EmployeeDashboardTestPage {}

@Component({
  standalone: true,
  template: 'Profile',
})
class EmployeeProfileTestPage {}

describe('one-time route guards', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        ApplicationTestPage,
        LoginTestPage,
        ConfirmationTestPage,
        EmployeeShellTestPage,
        EmployeeDashboardTestPage,
        EmployeeProfileTestPage,
      ],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'application', component: ApplicationTestPage },
          { path: 'login', component: LoginTestPage },
          {
            path: 'application/confirmation',
            component: ConfirmationTestPage,
            canActivate: [applicationConfirmationGuard],
          },
          {
            path: 'employee',
            component: EmployeeShellTestPage,
            canActivateChild: [employeePageGuard],
            children: [
              { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
              { path: 'dashboard', component: EmployeeDashboardTestPage },
              { path: 'profile', component: EmployeeProfileTestPage },
            ],
          },
        ]),
      ],
    }).compileComponents();
  });

  it('redirects direct confirmation visits to the application page', async () => {
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/application/confirmation');

    expect(TestBed.inject(Router).url).toBe('/application');
    expect(harness.routeNativeElement?.textContent).toContain('Application');
  });

  it('allows one visit after access is granted, then blocks another visit', async () => {
    TestBed.inject(OneTimeRouteAccess).grantOnce('application-confirmation');
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/application/confirmation');
    expect(TestBed.inject(Router).url).toBe('/application/confirmation');
    expect(harness.routeNativeElement?.textContent).toContain('Confirmation');

    await harness.navigateByUrl('/application');
    await harness.navigateByUrl('/application/confirmation');

    expect(TestBed.inject(Router).url).toBe('/application');
  });

  it('redirects direct employee dashboard visits to employee login', async () => {
    const harness = await RouterTestingHarness.create();

    const navigation = harness.navigateByUrl('/employee/dashboard');
    await new Promise(resolve => setTimeout(resolve, 0));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/employees/me')
      .flush({}, { status: 401, statusText: 'Unauthorized' });
    await navigation;

    expect(TestBed.inject(Router).url).toBe('/login');
    expect(harness.routeNativeElement?.textContent).toContain('Login');
  });

  it('allows employee dashboard access for an authenticated session', async () => {
    const harness = await RouterTestingHarness.create();

    const navigation = harness.navigateByUrl('/employee/dashboard');
    await new Promise(resolve => setTimeout(resolve, 0));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/employees/me')
      .flush({ id: 12, name: 'Employee', email: 'employee@example.com' });
    await navigation;

    expect(TestBed.inject(Router).url).toBe('/employee/dashboard');
    expect(harness.routeNativeElement?.textContent).toContain('Dashboard');
  });

  it('redirects the employee root route to the dashboard', async () => {
    const harness = await RouterTestingHarness.create();

    const navigation = harness.navigateByUrl('/employee');
    await new Promise(resolve => setTimeout(resolve, 0));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/employees/me')
      .flush({ id: 12, name: 'Employee', email: 'employee@example.com' });
    await navigation;

    expect(TestBed.inject(Router).url).toBe('/employee/dashboard');
    expect(harness.routeNativeElement?.textContent).toContain('Dashboard');
  });

  it('allows employee profile access for an authenticated session', async () => {
    const harness = await RouterTestingHarness.create();

    const navigation = harness.navigateByUrl('/employee/profile');
    await new Promise(resolve => setTimeout(resolve, 0));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/employees/me')
      .flush({ id: 12, name: 'Employee', email: 'employee@example.com' });
    await navigation;

    expect(TestBed.inject(Router).url).toBe('/employee/profile');
    expect(harness.routeNativeElement?.textContent).toContain('Profile');
  });
});
