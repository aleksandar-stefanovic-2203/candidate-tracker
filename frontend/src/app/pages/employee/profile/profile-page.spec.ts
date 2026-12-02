import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { EmployeeProfilePage } from './profile-page';

describe('EmployeeProfilePage', () => {
  let httpTesting: HttpTestingController;
  let navigationTarget: string | null;

  beforeEach(async () => {
    navigationTarget = null;
    await TestBed.configureTestingModule({
      imports: [EmployeeProfilePage],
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

  it('loads and displays the signed-in employee profile', () => {
    const fixture = TestBed.createComponent(EmployeeProfilePage);
    fixture.detectChanges();

    httpTesting.expectOne('/api/employees/me').flush({
      id: 12,
      name: 'Alex Employee',
      email: 'employee@example.com',
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Alex Employee');
    expect(fixture.nativeElement.textContent).toContain('employee@example.com');
    expect(fixture.nativeElement.querySelector('app-employee-password-change-form')).not.toBeNull();
  });

  it('invalidates the session and navigates to login on logout', async () => {
    const fixture = TestBed.createComponent(EmployeeProfilePage);
    fixture.detectChanges();
    httpTesting.expectOne('/api/employees/me').flush({
      id: 12,
      name: 'Alex Employee',
      email: 'employee@example.com',
    });
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.logout-button').click();
    const request = httpTesting.expectOne('/api/employees/logout');
    expect(request.request.method).toBe('POST');
    request.flush(null, { status: 204, statusText: 'No Content' });
    await fixture.whenStable();

    expect(navigationTarget).toBe('/login');
  });
});
