import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { ApiError, toApiError } from '../core/api-error';
import { ErrorMessage } from '../shared/error-message';
import { BUSINESS_TYPE_LABELS } from '../shared/labels';
import { CancellationForm } from './cancellation-form';
import { EndorsementForm } from './endorsement-form';
import { PolicyDetails } from './policy.model';
import { PolicyService } from './policy.service';

@Component({
  selector: 'app-policy-detail',
  imports: [CurrencyPipe, DatePipe, ErrorMessage, EndorsementForm, CancellationForm],
  templateUrl: './policy-detail.html',
})
export class PolicyDetail implements OnInit {
  private readonly policies = inject(PolicyService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly typeLabels = BUSINESS_TYPE_LABELS;
  protected readonly policy = signal<PolicyDetails | null>(null);
  protected readonly error = signal<ApiError | null>(null);

  ngOnInit(): void {
    this.policies.get(this.id()).subscribe({
      next: (policy) => this.policy.set(policy),
      error: (response) => this.error.set(toApiError(response)),
    });
  }
}
