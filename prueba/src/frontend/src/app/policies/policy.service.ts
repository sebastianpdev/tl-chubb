import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PolicyDetails } from './policy.model';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly http = inject(HttpClient);

  issue(quoteId: number): Observable<PolicyDetails> {
    return this.http.post<PolicyDetails>('/api/policies', { quoteId });
  }

  get(id: number): Observable<PolicyDetails> {
    return this.http.get<PolicyDetails>(`/api/policies/${id}`);
  }
}
