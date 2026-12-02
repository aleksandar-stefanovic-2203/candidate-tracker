import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { EmployeeNavigation } from '../../../shared/employee-navigation/employee-navigation';

@Component({
  selector: 'app-employee-page',
  imports: [EmployeeNavigation, RouterOutlet],
  templateUrl: './employee-page.html',
  styleUrl: './employee-page.scss',
})
export class EmployeePage {}
