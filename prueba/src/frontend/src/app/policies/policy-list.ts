import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, EMPTY, Subject, switchMap } from 'rxjs';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { Page } from '../shared/page';
import { Pager } from '../shared/pager';
import { PolicySearch, PolicyStatus, PolicySummary } from './policy.model';
import { PolicyService } from './policy.service';

@Component({
  selector: 'app-policy-list',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink, ErrorMessage, Pager],
  templateUrl: './policy-list.html',
})
export class PolicyList {
  private readonly policies = inject(PolicyService);
  private readonly searches = new Subject<PolicySearch>();

  protected text = '';
  protected status: PolicyStatus | '' = '';
  protected readonly page = signal<Page<PolicySummary> | null>(null);
  protected readonly error = signal<ApiError | null>(null);

  constructor() {
    this.searches
      .pipe(
        // A newer search cancels the previous one, so old results never overwrite new ones.
        switchMap((search) =>
          this.policies.search(search).pipe(
            catchError((response) => {
              this.error.set(toApiError(response));
              this.page.set(null);
              return EMPTY;
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((result) => this.page.set(result));
    this.search(0);
  }

  protected search(page: number): void {
    this.error.set(null);
    this.searches.next({ q: this.text, status: this.status, page });
  }
}
