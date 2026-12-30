import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Cancellation, Endorsement, PolicyDetails } from './policy.model';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly http = inject(HttpClient);

  issue(quoteId: number): Observable<PolicyDetails> {
    return this.http.post<PolicyDetails>('/api/policies', { quoteId });
  }

  get(id: number): Observable<PolicyDetails> {
    return this.http.get<PolicyDetails>(`/api/policies/${id}`);
  }

  endorse(id: number, endorsement: Endorsement): Observable<PolicyDetails> {
    return this.http.post<PolicyDetails>(`/api/policies/${id}/endorsements`, endorsement);
  }

  cancel(id: number, cancellation: Cancellation): Observable<PolicyDetails> {
    return this.http.post<PolicyDetails>(`/api/policies/${id}/cancellation`, cancellation);
  }
}
