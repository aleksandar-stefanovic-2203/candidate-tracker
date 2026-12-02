import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EmployeeProfilePage } from './profile-page';

describe('EmployeeProfilePage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeeProfilePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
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
});
