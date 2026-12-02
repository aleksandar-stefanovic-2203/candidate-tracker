import { Component, OnInit, inject, signal } from '@angular/core';
import type { ApplicationRecord } from '../../../models/application.model';
import { ApplicationService } from '../../../services/application.service';

@Component({
  selector: 'app-employee-dashboard-page',
  templateUrl: './dashboard-page.html',
  styleUrl: './dashboard-page.scss',
})
export class EmployeeDashboardPage implements OnInit {
  private readonly applicationService = inject(ApplicationService);

  readonly applications = signal<ApplicationRecord[]>([]);
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);

  ngOnInit(): void {
    this.applicationService.getApplications().subscribe({
      next: (applications) => {
        this.applications.set(applications);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to load applications.', error);
        this.loadError.set('Prijave trenutno nije moguće učitati.');
        this.isLoading.set(false);
      },
    });
  }

  formatReceivedAt(value: string): string {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return '—';
    }

    return new Intl.DateTimeFormat('sr-RS', {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(date);
  }
}
