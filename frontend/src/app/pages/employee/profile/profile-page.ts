import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import type { EmployeeLoginResponse } from '../../../models/employee.model';
import { EmployeeService } from '../../../services/employee.service';
import { EmployeePasswordChangeForm } from '../password-change-form/password-change-form';

@Component({
  selector: 'app-employee-profile-page',
  imports: [EmployeePasswordChangeForm],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.scss',
})
export class EmployeeProfilePage implements OnInit {
  private readonly employeeService = inject(EmployeeService);
  private readonly router = inject(Router);

  readonly employee = signal<EmployeeLoginResponse | null>(null);
  readonly loadError = signal<string | null>(null);
  readonly isLoggingOut = signal(false);
  readonly logoutError = signal<string | null>(null);

  ngOnInit(): void {
    this.employeeService.currentEmployee().subscribe({
      next: (employee) => this.employee.set(employee),
      error: (error: unknown) => {
        console.error('Unable to load employee profile.', error);
        this.loadError.set('Profil trenutno nije moguće učitati.');
      },
    });
  }

  logout(): void {
    if (this.isLoggingOut()) {
      return;
    }

    this.isLoggingOut.set(true);
    this.logoutError.set(null);
    this.employeeService.logout().subscribe({
      next: () => {
        void this.router.navigateByUrl('/login').then((navigated) => {
          if (!navigated) {
            this.isLoggingOut.set(false);
            this.logoutError.set('Odjava je uspela, ali stranica za prijavu nije mogla da se otvori.');
          }
        }).catch((error: unknown) => {
          console.error('Employee logged out but login navigation failed.', error);
          this.isLoggingOut.set(false);
          this.logoutError.set('Odjava je uspela, ali stranica za prijavu nije mogla da se otvori.');
        });
      },
      error: (error: unknown) => {
        console.error('Unable to log out employee.', error);
        this.isLoggingOut.set(false);
        this.logoutError.set('Odjava trenutno nije uspela. Pokušajte ponovo.');
      },
    });
  }
}
