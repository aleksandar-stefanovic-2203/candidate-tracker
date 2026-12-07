import type { ApplicationStatus } from './application.model';

export interface ApplicationStatusLog {
  id: number;
  oldStatus: ApplicationStatus;
  newStatus: ApplicationStatus;
  changedAt: string;
  employeeId: number;
  employeeName: string;
}
