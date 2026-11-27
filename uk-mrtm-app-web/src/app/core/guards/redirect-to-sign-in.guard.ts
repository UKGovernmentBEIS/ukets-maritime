import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';

import { from, map } from 'rxjs';

import { AuthService } from '@core/services';

export const canRedirectToSignIn: CanActivateFn = () => {
  const authService = inject(AuthService);

  return from(authService.login({ redirectUri: authService.baseRedirectUri })).pipe(map(() => true));
};
