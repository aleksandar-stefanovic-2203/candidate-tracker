export interface EmployeeLoginRequest {
  email: string;
  password: string;
}

export interface EmployeeLoginResponse {
  id: number;
  name: string;
  email: string;
}

export interface EmployeePasswordChangeRequest {
  currentPassword: string;
  newPassword: string;
}
