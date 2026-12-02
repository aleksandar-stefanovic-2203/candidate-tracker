export interface ApplicationSubmission {
  name: string;
  email: string;
  phone_number: string;
  job_position_id: number | null;
  recommendation: string;
  message: string | null;
  consent_given_at: string;
}

export interface ApplicationSubmissionResponse {
  id: number;
  status: string;
  received_at: string;
}

export type ApplicationStatus =
  | 'NEW'
  | 'INVITED'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'POTENTIAL_CANDIDATE';

export interface ApplicationRecord {
  id: number;
  name: string;
  email: string;
  phoneNumber: string;
  jobPosition: {
    id: number;
    title: string;
    active: boolean;
  } | null;
  recommendation: string;
  cvOriginalName: string;
  cvStoredName: string;
  cvSizeBytes: number;
  message: string | null;
  consentGivenAt: string;
  receivedAt: string;
  status: ApplicationStatus;
}
