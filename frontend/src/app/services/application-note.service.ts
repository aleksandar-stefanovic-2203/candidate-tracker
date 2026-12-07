import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type { ApplicationNote } from '../models/application-note.model';

@Injectable({
  providedIn: 'root',
})
export class ApplicationNoteService {
  private readonly http = inject(HttpClient);

  getApplicationNotes(applicationId: number): Observable<ApplicationNote[]> {
    return this.http.get<ApplicationNote[]>(`/api/applications/${applicationId}/notes`);
  }

  createApplicationNote(applicationId: number, message: string): Observable<ApplicationNote> {
    return this.http.post<ApplicationNote>(`/api/applications/${applicationId}/notes`, { message });
  }
}
