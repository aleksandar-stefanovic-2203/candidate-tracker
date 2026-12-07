import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type { JobPosition } from '../models/job-position.model';

@Injectable({
  providedIn: 'root',
})
export class JobPositionService {
  private readonly http = inject(HttpClient);

  getJobPositions(active?: boolean): Observable<JobPosition[]> {
    if (active === undefined) {
      return this.http.get<JobPosition[]>('/api/positions');
    }

    return this.http.get<JobPosition[]>('/api/positions', { params: { active: String(active) } });
  }

  updateActiveStatus(id: number, active: boolean): Observable<JobPosition> {
    return this.http.patch<JobPosition>(`/api/positions/${id}/active`, { active });
  }

  createPosition(title: string): Observable<JobPosition> {
    return this.http.post<JobPosition>('/api/positions', { title });
  }

  renamePosition(id: number, title: string): Observable<JobPosition> {
    return this.http.patch<JobPosition>(`/api/positions/${id}/title`, { title });
  }
}
