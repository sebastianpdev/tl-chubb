import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../shared/page';
import { NewQuote, Quote, ReviewDecision } from './quote.model';

@Injectable({ providedIn: 'root' })
export class QuoteService {
  private readonly http = inject(HttpClient);

  create(quote: NewQuote): Observable<Quote> {
    return this.http.post<Quote>('/api/quotes', quote);
  }

  review(id: number, decision: ReviewDecision, reason: string): Observable<Quote> {
    return this.http.post<Quote>(`/api/quotes/${id}/review`, { decision, reason });
  }

  pendingReview(page: number): Observable<Page<Quote>> {
    return this.http.get<Page<Quote>>('/api/quotes', {
      params: { status: 'PENDING_REVIEW', page },
    });
  }

  get(id: number): Observable<Quote> {
    return this.http.get<Quote>(`/api/quotes/${id}`);
  }
}
