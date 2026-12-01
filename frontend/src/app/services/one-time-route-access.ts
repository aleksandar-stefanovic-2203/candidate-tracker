import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class OneTimeRouteAccess {
  private readonly availableRoutes = new Set<OneTimeRouteAccessKey>();

  grantOnce(route: OneTimeRouteAccessKey): void {
    this.availableRoutes.add(route);
  }

  consumeOnce(route: OneTimeRouteAccessKey): boolean {
    const wasAvailable = this.availableRoutes.has(route);
    this.availableRoutes.delete(route);
    return wasAvailable;
  }

  revoke(route: OneTimeRouteAccessKey): void {
    this.availableRoutes.delete(route);
  }
}

export type OneTimeRouteAccessKey = 'application-confirmation' | 'employee-dashboard';
