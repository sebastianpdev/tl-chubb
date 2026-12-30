import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ApiError, toApiError } from '../core/api-error';
import { PolicyService } from '../policies/policy.service';
import { ErrorMessage } from '../shared/error-message';
import { BUSINESS_TYPE_LABELS } from '../shared/labels';
import { Quote, QuoteStatus } from './quote.model';
import { QuoteService } from './quote.service';
import { ReviewForm } from './review-form';

const STATUS_LABELS: Record<QuoteStatus, string> = {
  READY: 'Ready to issue',
  PENDING_REVIEW: 'Waiting for review',
  APPROVED: 'Approved, ready to issue',
  REJECTED: 'Rejected',
  ISSUED: 'Issued',
  EXPIRED: 'Expired',
};

@Component({
  selector: 'app-quote-detail',
  imports: [CurrencyPipe, DatePipe, RouterLink, ErrorMessage, ReviewForm],
  templateUrl: './quote-detail.html',
})
export class QuoteDetail implements OnInit {
  private readonly quotes = inject(QuoteService);
  private readonly policies = inject(PolicyService);
  private readonly router = inject(Router);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly typeLabels = BUSINESS_TYPE_LABELS;
  protected readonly statusLabels = STATUS_LABELS;
  protected readonly quote = signal<Quote | null>(null);
  protected readonly error = signal<ApiError | null>(null);
  protected readonly issuing = signal(false);

  ngOnInit(): void {
    this.load();
  }

  protected issue(): void {
    this.issuing.set(true);
    this.error.set(null);
    this.policies.issue(this.id()).subscribe({
      next: (policy) => this.router.navigate(['/policies', policy.id]),
      error: (response) => {
        this.error.set(toApiError(response));
        this.issuing.set(false);
        this.load(); // the quote may have changed: expired or issued by someone else
      },
    });
  }

  private load(): void {
    this.quotes.get(this.id()).subscribe({
      next: (quote) => this.quote.set(quote),
      error: (response) => this.error.set(toApiError(response)),
    });
  }
}
