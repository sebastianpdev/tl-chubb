import { Component, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { applyFieldErrors, fieldMessage } from '../shared/form-errors';
import { PolicyDetails } from './policy.model';
import { PolicyService } from './policy.service';

@Component({
  selector: 'app-endorsement-form',
  imports: [ReactiveFormsModule, ErrorMessage],
  templateUrl: './endorsement-form.html',
})
export class EndorsementForm {
  private readonly policies = inject(PolicyService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly policyId = input.required<number>();
  readonly changed = output<PolicyDetails>();

  protected readonly saving = signal(false);
  protected readonly error = signal<ApiError | null>(null);

  readonly form = this.fb.group({
    insuredValue: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(10000),
      Validators.max(2000000),
    ]),
    effectiveDate: ['', Validators.required],
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected message(field: keyof typeof this.form.controls): string | null {
    return fieldMessage(this.form.controls[field]);
  }

  submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.policies
      .endorse(this.policyId(), { ...value, insuredValue: value.insuredValue! })
      .subscribe({
        next: (policy) => {
          this.form.reset();
          this.saving.set(false);
          this.changed.emit(policy);
        },
        error: (response) => {
          const error = toApiError(response);
          applyFieldErrors(this.form, error);
          this.error.set(error);
          this.saving.set(false);
        },
      });
  }
}
