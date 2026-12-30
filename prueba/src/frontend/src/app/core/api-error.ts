import { HttpErrorResponse } from '@angular/common/http';

export interface FieldError {
  field: string;
  message: string;
}

export interface ApiError {
  code: string;
  message: string;
  fields: FieldError[];
}

/** Turns any failed request into the shape the screens show. */
export function toApiError(error: unknown): ApiError {
  const body = error instanceof HttpErrorResponse ? error.error : null;
  if (body && typeof body.code === 'string') {
    return { code: body.code, message: body.detail, fields: body.errors ?? [] };
  }
  return { code: 'UNREACHABLE', message: 'The server cannot be reached. Try again.', fields: [] };
}
