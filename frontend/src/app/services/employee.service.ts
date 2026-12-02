import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';
import type {
  EmployeeLoginRequest,
  EmployeeLoginResponse,
  EmployeePasswordChangeRequest,
} from '../models/employee.model';

@Injectable({
  providedIn: 'root',
})
export class EmployeeService {
  private readonly http = inject(HttpClient);

  login(credentials: EmployeeLoginRequest): Observable<EmployeeLoginResponse> {
    return this.http.post<EmployeeLoginResponse>('/api/employees/login', credentials);
  }

  currentEmployee(): Observable<EmployeeLoginResponse> {
    return this.http.get<EmployeeLoginResponse>('/api/employees/me');
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/employees/logout', {});
  }

  changePassword(request: EmployeePasswordChangeRequest): Observable<void> {
    return this.http.put<void>('/api/employees/me/password', request);
  }
}
