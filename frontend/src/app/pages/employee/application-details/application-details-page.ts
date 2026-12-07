import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DomSanitizer, type SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import type { ApplicationRecord, ApplicationStatus } from '../../../models/application.model';
import type { ApplicationNote } from '../../../models/application-note.model';
import type { ApplicationStatusLog } from '../../../models/application-status-log.model';
import { ApplicationService } from '../../../services/application.service';
import { ApplicationNoteService } from '../../../services/application-note.service';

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
  private readonly applicationNoteService = inject(ApplicationNoteService);
  private readonly sanitizer = inject(DomSanitizer);

  readonly application = signal<ApplicationRecord | null>(null);
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly cvPreviewUrl = signal<SafeResourceUrl | null>(null);
  readonly cvDownloadUrl = signal<string | null>(null);
  readonly notes = signal<ApplicationNote[]>([]);
  readonly sortedNotes = computed(() =>
    [...this.notes()].sort(
      (left, right) =>
        Date.parse(right.createdAt) - Date.parse(left.createdAt),
    ),
  );
  readonly notesLoading = signal(true);
  readonly notesError = signal<string | null>(null);
  readonly noteMessage = signal('');
  readonly isCreatingNote = signal(false);
  readonly statusOptions = [
    { value: 'NEW', label: 'Nova prijava' },
    { value: 'INVITED', label: 'Poziv poslat' },
    { value: 'ACCEPTED', label: 'Prijava prihvaćena' },
    { value: 'REJECTED', label: 'Prijava odbijena' },
    { value: 'POTENTIAL_CANDIDATE', label: 'Potencijalni kandidat' },
  ] as const;
  readonly statusHistory = signal<ApplicationStatusLog[]>([]);
  readonly sortedStatusHistory = computed(() =>
    [...this.statusHistory()].sort(
      (left, right) =>
        Date.parse(right.changedAt) - Date.parse(left.changedAt),
    ),
  );
  readonly statusHistoryLoading = signal(true);
  readonly statusError = signal<string | null>(null);
  readonly isUpdatingStatus = signal(false);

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
        this.loadNotes(applicationId);
        this.loadStatusHistory(applicationId);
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

  setNoteMessage(event: Event): void {
    this.noteMessage.set((event.target as HTMLTextAreaElement).value);
  }

  updateStatus(event: Event): void {
    const application = this.application();
    const status = (event.target as HTMLSelectElement).value as ApplicationStatus;
    if (!application || status === application.status) {
      return;
    }

    this.statusError.set(null);
    this.isUpdatingStatus.set(true);
    this.applicationService.updateApplicationStatus(application.id, status).subscribe({
      next: (updated) => {
        this.application.set(updated);
        this.loadStatusHistory(application.id);
        this.isUpdatingStatus.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to update application status.', error);
        this.statusError.set('Status prijave nije moguće promeniti.');
        this.isUpdatingStatus.set(false);
      },
    });
  }

  createNote(): void {
    const application = this.application();
    const message = this.noteMessage().trim();
    if (!application) {
      return;
    }
    if (!message) {
      this.notesError.set('Unesite tekst beleške.');
      return;
    }

    this.notesError.set(null);
    this.isCreatingNote.set(true);
    this.applicationNoteService.createApplicationNote(application.id, message).subscribe({
      next: (note) => {
        this.notes.update((notes) => [note, ...notes]);
        this.noteMessage.set('');
        this.isCreatingNote.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to create application note.', error);
        this.notesError.set('Belešku trenutno nije moguće dodati.');
        this.isCreatingNote.set(false);
      },
    });
  }

  private loadNotes(applicationId: number): void {
    this.applicationNoteService.getApplicationNotes(applicationId).subscribe({
      next: (notes) => {
        this.notes.set(notes);
        this.notesLoading.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to load application notes.', error);
        this.notesError.set('Beleške trenutno nije moguće učitati.');
        this.notesLoading.set(false);
      },
    });
  }

  private loadStatusHistory(applicationId: number): void {
    this.statusHistoryLoading.set(true);
    this.applicationService.getApplicationStatusHistory(applicationId).subscribe({
      next: (history) => {
        this.statusHistory.set(history);
        this.statusHistoryLoading.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to load application status history.', error);
        this.statusError.set('Istoriju statusa nije moguće učitati.');
        this.statusHistoryLoading.set(false);
      },
    });
  }
}
