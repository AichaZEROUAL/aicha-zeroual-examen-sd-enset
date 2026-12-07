import { HttpErrorResponse } from '@angular/common/http';

/** Tous les appels passent par la passerelle. */
export const API_URL = 'http://localhost:8080/api';

export function errorMessage(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'La passerelle est injoignable.';
  }
  return error.error?.error ?? `Erreur ${error.status}`;
}
