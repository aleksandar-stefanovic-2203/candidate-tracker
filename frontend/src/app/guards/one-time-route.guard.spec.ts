import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { OneTimeRouteAccess } from '../services/one-time-route-access';
import { applicationConfirmationGuard, employeeDashboardGuard } from './one-time-route.guard';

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
  template: 'Dashboard',
})
class DashboardTestPage {}

describe('one-time route guards', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApplicationTestPage, LoginTestPage, ConfirmationTestPage, DashboardTestPage],
      providers: [
        provideRouter([
          { path: 'application', component: ApplicationTestPage },
          { path: 'login', component: LoginTestPage },
          {
            path: 'application/confirmation',
            component: ConfirmationTestPage,
            canActivate: [applicationConfirmationGuard],
          },
          {
            path: 'dashboard',
            component: DashboardTestPage,
            canActivate: [employeeDashboardGuard],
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

  it('redirects direct dashboard visits to employee login', async () => {
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/dashboard');

    expect(TestBed.inject(Router).url).toBe('/login');
    expect(harness.routeNativeElement?.textContent).toContain('Login');
  });

  it('allows one dashboard visit after login, then blocks another visit', async () => {
    TestBed.inject(OneTimeRouteAccess).grantOnce('employee-dashboard');
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/dashboard');
    expect(TestBed.inject(Router).url).toBe('/dashboard');
    expect(harness.routeNativeElement?.textContent).toContain('Dashboard');

    await harness.navigateByUrl('/login');
    await harness.navigateByUrl('/dashboard');

    expect(TestBed.inject(Router).url).toBe('/login');
  });
});
