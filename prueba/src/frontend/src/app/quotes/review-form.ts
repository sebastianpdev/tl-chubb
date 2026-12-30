import { Component, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { applyFieldErrors, fieldMessage } from '../shared/form-errors';
import { Quote, ReviewDecision } from './quote.model';
import { QuoteService } from './quote.service';

@Component({
  selector: 'app-review-form',
  imports: [ReactiveFormsModule, ErrorMessage],
  templateUrl: './review-form.html',
})
export class ReviewForm {
  private readonly quotes = inject(QuoteService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly quoteId = input.required<number>();
  readonly reviewed = output<Quote>();

  protected readonly saving = signal(false);
  protected readonly error = signal<ApiError | null>(null);

  readonly form = this.fb.group({
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected message(): string | null {
    return fieldMessage(this.form.controls.reason);
  }

  decide(decision: ReviewDecision): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    this.quotes.review(this.quoteId(), decision, this.form.getRawValue().reason).subscribe({
      next: (quote) => this.reviewed.emit(quote),
      error: (response) => {
        const error = toApiError(response);
        applyFieldErrors(this.form, error);
        this.error.set(error);
        this.saving.set(false);
      },
    });
  }
}
