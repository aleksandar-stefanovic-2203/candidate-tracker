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
