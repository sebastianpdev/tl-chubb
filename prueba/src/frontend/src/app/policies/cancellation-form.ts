import { Component, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { applyFieldErrors, fieldMessage } from '../shared/form-errors';
import { PolicyDetails } from './policy.model';
import { PolicyService } from './policy.service';

@Component({
  selector: 'app-cancellation-form',
  imports: [ReactiveFormsModule, ErrorMessage],
  templateUrl: './cancellation-form.html',
})
export class CancellationForm {
  private readonly policies = inject(PolicyService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly policyId = input.required<number>();
  readonly changed = output<PolicyDetails>();

  protected readonly saving = signal(false);
  protected readonly error = signal<ApiError | null>(null);

  readonly form = this.fb.group({
    effectiveDate: ['', Validators.required],
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected message(field: keyof typeof this.form.controls): string | null {
    return fieldMessage(this.form.controls[field]);
  }

  submit(): void {
    this.form.markAllAsTouched();
    // Cancellation cannot be undone, so ask first.
    if (this.form.invalid || !confirm('Cancel this policy? This cannot be undone.')) {
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    this.policies.cancel(this.policyId(), this.form.getRawValue()).subscribe({
      next: (policy) => this.changed.emit(policy),
      error: (response) => {
        const error = toApiError(response);
        applyFieldErrors(this.form, error);
        this.error.set(error);
        this.saving.set(false);
      },
    });
  }
}
