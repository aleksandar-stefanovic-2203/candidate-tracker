import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { OneTimeRouteAccess, OneTimeRouteAccessKey } from '../services/one-time-route-access';
import { catchError, map, of } from 'rxjs';
import { EmployeeService } from '../services/employee.service';

function createOneTimeRouteGuard(
  route: OneTimeRouteAccessKey,
  fallbackUrl: string,
): CanActivateFn {
  return () => {
    const routeAccess = inject(OneTimeRouteAccess);
    if (routeAccess.consumeOnce(route)) {
      return true;
    }

    return inject(Router).parseUrl(fallbackUrl);
  };
}

export const applicationConfirmationGuard = createOneTimeRouteGuard(
  'application-confirmation',
  '/application',
);
export const employeeDashboardGuard: CanActivateFn = () => {
  const employeeService = inject(EmployeeService);
  const router = inject(Router);

  return employeeService.currentEmployee().pipe(
    map(() => true),
    catchError(() => of(router.parseUrl('/login'))),
  );
};
