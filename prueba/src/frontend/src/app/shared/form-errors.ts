import { AbstractControl, FormGroup } from '@angular/forms';
import { ApiError } from '../core/api-error';

/** Puts the API's field errors on the matching form controls. */
export function applyFieldErrors(form: FormGroup, error: ApiError): void {
  for (const { field, message } of error.fields) {
    form.get(field)?.setErrors({ server: message });
  }
}

/** The text to show under a field, or null when there is nothing to say. */
export function fieldMessage(control: AbstractControl): string | null {
  const errors = control.errors;
  if (!errors || !(control.touched || errors['server'])) {
    return null;
  }
  if (errors['server']) {
    return errors['server'];
  }
  if (errors['required']) {
    return 'is required';
  }
  if (errors['maxlength']) {
    return `must have at most ${errors['maxlength'].requiredLength} characters`;
  }
  return 'must be between 10000 and 2000000';
}
