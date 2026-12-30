import { Component, input } from '@angular/core';
import { ApiError } from '../core/api-error';

@Component({
  selector: 'app-error-message',
  template: `
    @if (error(); as e) {
      <p class="error" role="alert">{{ e.message }}</p>
    }
  `,
})
export class ErrorMessage {
  readonly error = input<ApiError | null>(null);
}
