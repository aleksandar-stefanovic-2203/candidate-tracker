import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { OneTimeRouteAccess, OneTimeRouteAccessKey } from '../services/one-time-route-access';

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
export const employeeDashboardGuard = createOneTimeRouteGuard('employee-dashboard', '/login');
