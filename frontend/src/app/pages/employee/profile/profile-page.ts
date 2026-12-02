import { Component, OnInit, inject, signal } from '@angular/core';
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

  readonly employee = signal<EmployeeLoginResponse | null>(null);
  readonly loadError = signal<string | null>(null);

  ngOnInit(): void {
    this.employeeService.currentEmployee().subscribe({
      next: (employee) => this.employee.set(employee),
      error: (error: unknown) => {
        console.error('Unable to load employee profile.', error);
        this.loadError.set('Profil trenutno nije moguće učitati.');
      },
    });
  }
}
