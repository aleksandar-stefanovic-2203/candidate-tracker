import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { OneTimeRouteAccess } from '../../services/one-time-route-access';
import { LoginPage } from './login-page';

describe('LoginPage', () => {
  let httpTesting: HttpTestingController;
  let navigationTarget: string | null;

  beforeEach(async () => {
    navigationTarget = null;
    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: Router,
          useValue: {
            navigateByUrl: (url: string) => {
              navigationTarget = url;
              return Promise.resolve(true);
            },
          },
        },
      ],
    }).compileComponents();

    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('shows validation errors and does not send an invalid login request', () => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.detectChanges();

    fixture.componentInstance.submitLogin();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('#email-error')?.textContent).toContain(
      'Unesite imejl adresu.',
    );
    expect(fixture.nativeElement.querySelector('#password-error')?.textContent).toContain(
      'Unesite lozinku.',
    );
    httpTesting.expectNone('/api/employees/login');
  });

  it('posts credentials and navigates to the dashboard after successful login', async () => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.componentInstance.loginForm.setValue({
      email: 'employee@example.com',
      password: 'correct-password',
    });

    fixture.componentInstance.submitLogin();
    const request = httpTesting.expectOne('/api/employees/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'employee@example.com',
      password: 'correct-password',
    });
    request.flush({ id: 1, name: 'Employee', email: 'employee@example.com' });
    await fixture.whenStable();

    expect(navigationTarget).toBe('/dashboard');
    expect(TestBed.inject(OneTimeRouteAccess).consumeOnce('employee-dashboard')).toBe(true);
  });

  it('shows a useful error when credentials are rejected', async () => {
    const fixture = TestBed.createComponent(LoginPage);
    fixture.componentInstance.loginForm.setValue({
      email: 'employee@example.com',
      password: 'wrong-password',
    });

    fixture.componentInstance.submitLogin();
    httpTesting.expectOne('/api/employees/login').flush(
      {},
      { status: 401, statusText: 'Unauthorized' },
    );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent).toContain(
      'Imejl adresa ili lozinka nisu ispravni.',
    );
    expect(navigationTarget).toBeNull();
    expect(TestBed.inject(OneTimeRouteAccess).consumeOnce('employee-dashboard')).toBe(false);
  });
});
