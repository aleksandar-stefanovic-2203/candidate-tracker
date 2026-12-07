import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EmployeePasswordChangeForm } from './password-change-form';

describe('EmployeePasswordChangeForm', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeePasswordChangeForm],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('sends a password change and displays success', () => {
    const fixture = TestBed.createComponent(EmployeePasswordChangeForm);
    fixture.componentInstance.passwordForm.setValue({
      currentPassword: 'current-password',
      newPassword: 'new-password-123',
      confirmPassword: 'new-password-123',
    });

    fixture.componentInstance.submitPasswordChange();
    const request = httpTesting.expectOne('/api/employees/me/password');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      currentPassword: 'current-password',
      newPassword: 'new-password-123',
    });
    request.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Lozinka je uspešno promenjena.');
  });

  it('does not send a request if the new passwords do not match', () => {
    const fixture = TestBed.createComponent(EmployeePasswordChangeForm);
    fixture.componentInstance.passwordForm.setValue({
      currentPassword: 'current-password',
      newPassword: 'new-password-123',
      confirmPassword: 'different-password',
    });

    fixture.componentInstance.submitPasswordChange();

    httpTesting.expectNone('/api/employees/me/password');
    expect(fixture.componentInstance.passwordForm.hasError('passwordMismatch')).toBe(true);
  });

  it('does not send a password shorter than the centralized minimum', () => {
    const fixture = TestBed.createComponent(EmployeePasswordChangeForm);
    fixture.componentInstance.passwordForm.setValue({
      currentPassword: 'current-password',
      newPassword: 'short',
      confirmPassword: 'short',
    });

    fixture.componentInstance.submitPasswordChange();

    httpTesting.expectNone('/api/employees/me/password');
    expect(
      fixture.componentInstance.passwordForm.controls.newPassword.hasError('minlength'),
    ).toBe(true);
  });
});
