import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DomSanitizer, type SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import type { ApplicationRecord, ApplicationStatus } from '../../../models/application.model';
import { ApplicationService } from '../../../services/application.service';

const APPLICATION_STATUS_LABELS: Record<ApplicationStatus, string> = {
  NEW: 'Nova prijava',
  INVITED: 'Poziv poslat',
  ACCEPTED: 'Prijava prihvaćena',
  REJECTED: 'Prijava odbijena',
  POTENTIAL_CANDIDATE: 'Potencijalni kandidat',
};

@Component({
  selector: 'app-application-details-page',
  imports: [RouterLink],
  templateUrl: './application-details-page.html',
  styleUrl: './application-details-page.scss',
})
export class ApplicationDetailsPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly applicationService = inject(ApplicationService);
  private readonly sanitizer = inject(DomSanitizer);

  readonly application = signal<ApplicationRecord | null>(null);
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly cvPreviewUrl = signal<SafeResourceUrl | null>(null);
  readonly cvDownloadUrl = signal<string | null>(null);

  ngOnInit(): void {
    const rawId = this.route.snapshot.paramMap.get('id');
    const applicationId = Number(rawId);
    if (!rawId || !Number.isSafeInteger(applicationId) || applicationId < 1) {
      this.loadError.set('Prijava nije pronađena.');
      this.isLoading.set(false);
      return;
    }

    this.applicationService.getApplicationById(applicationId).subscribe({
      next: (application) => {
        this.application.set(application);
        this.cvPreviewUrl.set(
          this.sanitizer.bypassSecurityTrustResourceUrl(`/api/applications/${applicationId}/cv`),
        );
        this.cvDownloadUrl.set(`/api/applications/${applicationId}/cv?download=true`);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to load application details.', error);
        this.loadError.set(
          error instanceof HttpErrorResponse && error.status === 404
            ? 'Prijava nije pronađena.'
            : 'Detalje prijave trenutno nije moguće učitati.',
        );
        this.isLoading.set(false);
      },
    });
  }

  statusLabel(status: ApplicationStatus): string {
    return APPLICATION_STATUS_LABELS[status];
  }

  formatDate(value: string): string {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return '—';
    }

    return new Intl.DateTimeFormat('sr-RS', {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(date);
  }

  formatFileSize(sizeBytes: number): string {
    if (sizeBytes < 1024) {
      return `${sizeBytes} B`;
    }
    if (sizeBytes < 1024 * 1024) {
      return `${(sizeBytes / 1024).toFixed(1)} KB`;
    }

    return `${(sizeBytes / (1024 * 1024)).toFixed(1)} MB`;
  }
}
