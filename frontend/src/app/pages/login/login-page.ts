import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { EmployeeService } from '../../services/employee.service';
import { OneTimeRouteAccess } from '../../services/one-time-route-access';
import { PageHeader } from '../../shared/page-header/page-header';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, PageHeader],
  templateUrl: './login-page.html',
  styleUrl: './login-page.scss',
})
export class LoginPage {
  private readonly employeeService = inject(EmployeeService);
  private readonly routeAccess = inject(OneTimeRouteAccess);
  private readonly router = inject(Router);

  readonly loginForm = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required],
    }),
  });
  readonly isSubmitting = signal(false);
  readonly loginError = signal<string | null>(null);

  emailError(): string | null {
    const control = this.loginForm.controls.email;
    if (!control.touched) {
      return null;
    }
    if (control.hasError('required')) {
      return 'Unesite imejl adresu.';
    }
    if (control.hasError('email')) {
      return 'Unesite ispravnu imejl adresu.';
    }
    return null;
  }

  passwordError(): string | null {
    return this.loginForm.controls.password.touched &&
      this.loginForm.controls.password.hasError('required')
      ? 'Unesite lozinku.'
      : null;
  }

  submitLogin(): void {
    this.loginError.set(null);
    if (this.isSubmitting()) {
      return;
    }
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const credentials = this.loginForm.getRawValue();
    this.isSubmitting.set(true);
    this.loginForm.disable({ emitEvent: false });
    this.employeeService.login(credentials).subscribe({
      next: () => this.navigateToDashboard(),
      error: (error: unknown) => this.handleLoginError(error),
    });
  }

  private navigateToDashboard(): void {
    this.routeAccess.grantOnce('employee-dashboard');
    void this.router.navigateByUrl('/dashboard').then((navigated) => {
      this.isSubmitting.set(false);
      if (!navigated) {
        this.routeAccess.revoke('employee-dashboard');
        this.loginForm.enable({ emitEvent: false });
        this.loginError.set('Prijava je uspešna, ali stranica nije mogla da se otvori.');
      }
    }).catch((error: unknown) => {
      console.error('Employee login succeeded but dashboard navigation failed.', error);
      this.isSubmitting.set(false);
      this.routeAccess.revoke('employee-dashboard');
      this.loginForm.enable({ emitEvent: false });
      this.loginError.set('Prijava je uspešna, ali stranica nije mogla da se otvori.');
    });
  }

  private handleLoginError(error: unknown): void {
    console.error('Unable to log in employee.', error);
    this.isSubmitting.set(false);
    this.loginForm.enable({ emitEvent: false });
    this.loginError.set(
      error instanceof HttpErrorResponse && error.status === 401
        ? 'Imejl adresa ili lozinka nisu ispravni.'
        : 'Prijava trenutno nije uspela. Pokušajte ponovo.',
    );
  }
}
