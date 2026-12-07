import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type {
  ApplicationRecord,
  ApplicationSubmission,
  ApplicationSubmissionResponse,
} from '../models/application.model';
import type { ApplicationStatus } from '../models/application.model';
import type { ApplicationStatusLog } from '../models/application-status-log.model';

@Injectable({
  providedIn: 'root',
})
export class ApplicationService {
  private readonly http = inject(HttpClient);

  getApplications(): Observable<ApplicationRecord[]> {
    return this.http.get<ApplicationRecord[]>('/api/applications');
  }

  getApplicationById(id: number): Observable<ApplicationRecord> {
    return this.http.get<ApplicationRecord>(`/api/applications/${id}`);
  }

  submitApplication(
    application: ApplicationSubmission,
    cv: File,
  ): Observable<ApplicationSubmissionResponse> {
    const formData = new FormData();
    formData.append(
      'application',
      new Blob([JSON.stringify(application)], { type: 'application/json' }),
    );
    formData.append('cv', cv, cv.name);

    return this.http.post<ApplicationSubmissionResponse>('/api/applications', formData);
  }

  updateApplicationStatus(
    applicationId: number,
    status: ApplicationStatus,
  ): Observable<ApplicationRecord> {
    return this.http.patch<ApplicationRecord>(`/api/applications/${applicationId}/status`, { status });
  }

  getApplicationStatusHistory(
    applicationId: number,
  ): Observable<ApplicationStatusLog[]> {
    return this.http.get<ApplicationStatusLog[]>(
      `/api/applications/${applicationId}/status-history`,
    );
  }
}
