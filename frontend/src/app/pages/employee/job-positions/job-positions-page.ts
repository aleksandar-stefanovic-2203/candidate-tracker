import { Component, OnInit, computed, inject, signal } from '@angular/core';
import type { JobPosition } from '../../../models/job-position.model';
import { JobPositionService } from '../../../services/job-position.service';

@Component({
  selector: 'app-job-positions-page',
  templateUrl: './job-positions-page.html',
  styleUrl: './job-positions-page.scss',
})
export class JobPositionsPage implements OnInit {
  private readonly jobPositionService = inject(JobPositionService);

  readonly positions = signal<JobPosition[]>([]);
  readonly sortedPositions = computed(() =>
    [...this.positions()].sort((left, right) => left.title.localeCompare(right.title, 'sr-RS')),
  );
  readonly updatingPositionIds = signal<ReadonlySet<number>>(new Set<number>());
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly updateError = signal<string | null>(null);
  readonly newPositionTitle = signal('');
  readonly isCreating = signal(false);
  readonly createError = signal<string | null>(null);
  readonly editingPositionId = signal<number | null>(null);
  readonly editingTitle = signal('');
  readonly isRenaming = signal(false);
  readonly renameError = signal<string | null>(null);

  ngOnInit(): void {
    this.jobPositionService.getJobPositions().subscribe({
      next: (positions) => {
        this.positions.set(positions);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to load job positions.', error);
        this.loadError.set('Pozicije trenutno nije moguće učitati.');
        this.isLoading.set(false);
      },
    });
  }

  isUpdating(positionId: number): boolean {
    return this.updatingPositionIds().has(positionId);
  }

  toggleActiveStatus(position: JobPosition): void {
    if (this.isUpdating(position.id)) {
      return;
    }

    this.updateError.set(null);
    this.setUpdating(position.id, true);
    this.jobPositionService.updateActiveStatus(position.id, !position.active).subscribe({
      next: (updatedPosition) => {
        this.positions.update((positions) =>
          positions.map((item) => (item.id === updatedPosition.id ? updatedPosition : item)),
        );
        this.setUpdating(position.id, false);
      },
      error: (error: unknown) => {
        console.error('Unable to update job position status.', error);
        this.updateError.set('Status pozicije nije moguće promeniti. Pokušajte ponovo.');
        this.setUpdating(position.id, false);
      },
    });
  }

  setNewPositionTitle(event: Event): void {
    this.newPositionTitle.set((event.target as HTMLInputElement).value);
  }

  createPosition(): void {
    const title = this.newPositionTitle().trim();
    if (!title) {
      this.createError.set('Unesite naziv pozicije.');
      return;
    }

    this.createError.set(null);
    this.isCreating.set(true);
    this.jobPositionService.createPosition(title).subscribe({
      next: (position) => {
        this.positions.update((positions) => [...positions, position]);
        this.newPositionTitle.set('');
        this.isCreating.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to create job position.', error);
        this.createError.set('Poziciju nije moguće dodati. Naziv možda već postoji.');
        this.isCreating.set(false);
      },
    });
  }

  startRenaming(position: JobPosition): void {
    this.editingPositionId.set(position.id);
    this.editingTitle.set(position.title);
    this.renameError.set(null);
  }

  setEditingTitle(event: Event): void {
    this.editingTitle.set((event.target as HTMLInputElement).value);
  }

  cancelRenaming(): void {
    this.editingPositionId.set(null);
    this.editingTitle.set('');
    this.renameError.set(null);
  }

  savePositionTitle(position: JobPosition): void {
    const title = this.editingTitle().trim();
    if (!title) {
      this.renameError.set('Unesite naziv pozicije.');
      return;
    }

    this.renameError.set(null);
    this.isRenaming.set(true);
    this.jobPositionService.renamePosition(position.id, title).subscribe({
      next: (updatedPosition) => {
        this.positions.update((positions) =>
          positions.map((item) => (item.id === updatedPosition.id ? updatedPosition : item)),
        );
        this.cancelRenaming();
        this.isRenaming.set(false);
      },
      error: (error: unknown) => {
        console.error('Unable to rename job position.', error);
        this.renameError.set('Poziciju nije moguće preimenovati. Naziv možda već postoji.');
        this.isRenaming.set(false);
      },
    });
  }

  private setUpdating(positionId: number, isUpdating: boolean): void {
    this.updatingPositionIds.update((ids) => {
      const updatedIds = new Set(ids);
      if (isUpdating) {
        updatedIds.add(positionId);
      } else {
        updatedIds.delete(positionId);
      }
      return updatedIds;
    });
  }
}
