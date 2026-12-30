import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { BUSINESS_TYPE_LABELS, BusinessType } from '../shared/labels';
import { QuoteService } from './quote.service';

@Component({
  selector: 'app-quote-form',
  imports: [ReactiveFormsModule, ErrorMessage],
  templateUrl: './quote-form.html',
})
export class QuoteForm {
  private readonly quotes = inject(QuoteService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly businessTypes = Object.entries(BUSINESS_TYPE_LABELS) as [
    BusinessType,
    string,
  ][];
  protected readonly saving = signal(false);
  protected readonly error = signal<ApiError | null>(null);

  // Client checks are for quick feedback only; the API decides.
  readonly form = this.fb.group({
    businessName: ['', [Validators.required, Validators.maxLength(120)]],
    businessType: this.fb.control<BusinessType>('OFFICE', Validators.required),
    insuredValue: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(10000),
      Validators.max(2000000),
    ]),
    startDate: ['', Validators.required],
  });

  protected message(field: keyof typeof this.form.controls): string | null {
    const control = this.form.controls[field];
    if (!control.errors || !(control.touched || control.errors['server'])) {
      return null;
    }
    if (control.errors['server']) {
      return control.errors['server'];
    }
    if (control.errors['required']) {
      return 'is required';
    }
    if (control.errors['maxlength']) {
      return 'must have at most 120 characters';
    }
    return 'must be between 10000 and 2000000';
  }

  submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.quotes.create({ ...value, insuredValue: value.insuredValue! }).subscribe({
      next: (quote) => this.router.navigate(['/quotes', quote.id]),
      error: (response) => {
        const error = toApiError(response);
        for (const { field, message } of error.fields) {
          this.form.get(field)?.setErrors({ server: message });
        }
        this.error.set(error);
        this.saving.set(false);
      },
    });
  }
}
