import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import type { ApplicationRecord, ApplicationStatus } from '../../../models/application.model';
import { ApplicationService } from '../../../services/application.service';
import type { JobPosition } from '../../../models/job-position.model';
import { JobPositionService } from '../../../services/job-position.service';

const APPLICATION_STATUS_LABELS: Record<ApplicationStatus, string> = {
  NEW: 'Nova prijava',
  INVITED: 'Poziv poslat',
  ACCEPTED: 'Prijava prihvaćena',
  REJECTED: 'Prijava odbijena',
  POTENTIAL_CANDIDATE: 'Potencijalni kandidat',
};

const APPLICATION_STATUSES: ApplicationStatus[] = [
  'NEW',
  'INVITED',
  'ACCEPTED',
  'REJECTED',
  'POTENTIAL_CANDIDATE',
];
const APPLICATIONS_PER_PAGE = 20;
const GENERAL_APPLICATION_FILTER = 'general';

@Component({
  selector: 'app-employee-dashboard-page',
  templateUrl: './dashboard-page.html',
  styleUrl: './dashboard-page.scss',
})
export class EmployeeDashboardPage implements OnInit {
  private readonly applicationService = inject(ApplicationService);
  private readonly jobPositionService = inject(JobPositionService);
  private readonly router = inject(Router);

  readonly applications = signal<ApplicationRecord[]>([]);
  readonly positions = signal<JobPosition[]>([]);
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly positionsLoadError = signal(false);
  readonly searchQuery = signal('');
  readonly statusFilter = signal<ApplicationStatus | ''>('');
  readonly positionFilter = signal('');
  readonly currentPage = signal(1);
  readonly statusOptions = APPLICATION_STATUSES.map((status) => ({
    value: status,
    label: APPLICATION_STATUS_LABELS[status],
  }));
  readonly totalPages = computed(() =>
    Math.ceil(this.filteredApplications().length / APPLICATIONS_PER_PAGE),
  );
  readonly pagedApplications = computed(() => {
    const start = (this.currentPage() - 1) * APPLICATIONS_PER_PAGE;
    return this.filteredApplications().slice(start, start + APPLICATIONS_PER_PAGE);
  });
  readonly positionOptions = computed(() => {
    const options = new Map<string, string>();
    for (const position of this.positions()) {
      options.set(String(position.id), position.title);
    }

    let hasGeneralApplication = false;

    for (const application of this.applications()) {
      if (!application.jobPosition) {
        hasGeneralApplication = true;
      }
    }

    const positions = Array.from(options, ([value, label]) => ({ value, label })).sort(
      (left, right) => left.label.localeCompare(right.label, 'sr-RS'),
    );
    if (hasGeneralApplication) {
      positions.unshift({ value: GENERAL_APPLICATION_FILTER, label: 'Generalna prijava' });
    }

    return positions;
  });
  readonly filteredApplications = computed(() => {
    const query = this.searchQuery().trim().toLocaleLowerCase('sr-RS');
    const status = this.statusFilter();
    const position = this.positionFilter();

    return this.applications()
      .filter((application) => {
        const matchesSearch =
          !query ||
          application.name.toLocaleLowerCase('sr-RS').includes(query) ||
          application.email.toLocaleLowerCase('sr-RS').includes(query);
        const matchesStatus = !status || application.status === status;
        const matchesPosition =
          !position ||
          (position === GENERAL_APPLICATION_FILTER
            ? application.jobPosition === null
            : String(application.jobPosition?.id) === position);

        return matchesSearch && matchesStatus && matchesPosition;
      })
      .sort((left, right) => {
        const leftReceivedAt = Date.parse(left.receivedAt);
        const rightReceivedAt = Date.parse(right.receivedAt);

        if (Number.isNaN(leftReceivedAt)) {
          return Number.isNaN(rightReceivedAt) ? 0 : 1;
        }
        if (Number.isNaN(rightReceivedAt)) {
          return -1;
        }

        return rightReceivedAt - leftReceivedAt;
      });
  });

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

    this.jobPositionService.getJobPositions().subscribe({
      next: (positions) => this.positions.set(positions),
      error: (error: unknown) => {
        console.error('Unable to load job positions.', error);
        this.positionsLoadError.set(true);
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

  statusLabel(status: ApplicationStatus): string {
    return APPLICATION_STATUS_LABELS[status];
  }

  openApplicationDetails(applicationId: number): void {
    void this.router.navigate(['/employee/dashboard/application-details', applicationId]);
  }

  setSearchQuery(event: Event): void {
    const value = (event.target as HTMLInputElement | null)?.value ?? '';
    this.searchQuery.set(value);
    this.currentPage.set(1);
  }

  setStatusFilter(event: Event): void {
    const value = (event.target as HTMLSelectElement | null)?.value ?? '';
    this.statusFilter.set(APPLICATION_STATUSES.find((status) => status === value) ?? '');
    this.currentPage.set(1);
  }

  setPositionFilter(event: Event): void {
    const value = (event.target as HTMLSelectElement | null)?.value ?? '';
    const isPositionOption = this.positionOptions().some((option) => option.value === value);
    this.positionFilter.set(value === '' || isPositionOption ? value : '');
    this.currentPage.set(1);
  }

  setPage(page: number): void {
    const lastPage = Math.max(this.totalPages(), 1);
    this.currentPage.set(Math.min(Math.max(page, 1), lastPage));
  }

  clearFilters(): void {
    this.searchQuery.set('');
    this.statusFilter.set('');
    this.positionFilter.set('');
    this.currentPage.set(1);
  }
}
