import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { Page } from '../shared/page';
import { Pager } from '../shared/pager';
import { Quote } from './quote.model';
import { QuoteService } from './quote.service';

@Component({
  selector: 'app-review-queue',
  imports: [CurrencyPipe, RouterLink, ErrorMessage, Pager],
  templateUrl: './review-queue.html',
})
export class ReviewQueue implements OnInit {
  private readonly quotes = inject(QuoteService);

  protected readonly page = signal<Page<Quote> | null>(null);
  protected readonly error = signal<ApiError | null>(null);

  ngOnInit(): void {
    this.load(0);
  }

  protected load(page: number): void {
    this.error.set(null);
    this.quotes.pendingReview(page).subscribe({
      next: (result) => this.page.set(result),
      error: (response) => this.error.set(toApiError(response)),
    });
  }
}
