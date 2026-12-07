import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { EmployeeService } from '../../../services/employee.service';
import { PASSWORD_MAX_LENGTH, PASSWORD_MIN_LENGTH } from '../../../password-policy';

function passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
  const newPassword = control.get('newPassword')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  return confirmPassword && newPassword !== confirmPassword ? { passwordMismatch: true } : null;
}

@Component({
  selector: 'app-employee-password-change-form',
  imports: [ReactiveFormsModule],
  templateUrl: './password-change-form.html',
  styleUrl: './password-change-form.scss',
})
export class EmployeePasswordChangeForm {
  private readonly employeeService = inject(EmployeeService);

  readonly isSubmitting = signal(false);
  readonly successMessage = signal<string | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly passwordMinLength = PASSWORD_MIN_LENGTH;
  readonly passwordForm = new FormGroup(
    {
      currentPassword: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
      newPassword: new FormControl('', {
        nonNullable: true,
        validators: [
          Validators.required,
          Validators.minLength(PASSWORD_MIN_LENGTH),
          Validators.maxLength(PASSWORD_MAX_LENGTH),
        ],
      }),
      confirmPassword: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
    },
    { validators: passwordMatchValidator },
  );

  submitPasswordChange(): void {
    this.successMessage.set(null);
    this.errorMessage.set(null);

    if (this.isSubmitting()) {
      return;
    }
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const { currentPassword, newPassword } = this.passwordForm.getRawValue();
    this.isSubmitting.set(true);
    this.passwordForm.disable({ emitEvent: false });
    this.employeeService.changePassword({ currentPassword, newPassword }).subscribe({
      next: () => {
        this.passwordForm.reset();
        this.passwordForm.enable({ emitEvent: false });
        this.isSubmitting.set(false);
        this.successMessage.set('Lozinka je uspešno promenjena.');
      },
      error: (error: unknown) => {
        console.error('Unable to change employee password.', error);
        this.passwordForm.enable({ emitEvent: false });
        this.isSubmitting.set(false);
        this.errorMessage.set(
          error instanceof HttpErrorResponse && error.status === 401
            ? 'Sesija je istekla. Prijavite se ponovo.'
            : 'Trenutna lozinka nije ispravna ili nova lozinka nije podržana.',
        );
      },
    });
  }
}
