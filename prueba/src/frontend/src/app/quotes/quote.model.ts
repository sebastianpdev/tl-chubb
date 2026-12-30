import { BusinessType } from '../shared/labels';

export type QuoteStatus =
  'READY' | 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED' | 'ISSUED' | 'EXPIRED';

export type ReviewDecision = 'APPROVE' | 'REJECT';

export interface Review {
  decision: ReviewDecision;
  reason: string;
  reviewedBy: string;
  reviewedAt: string;
}

export interface Quote {
  id: number;
  quoteNumber: string;
  businessName: string;
  businessType: BusinessType;
  insuredValue: number;
  startDate: string;
  annualPremium: number;
  status: QuoteStatus;
  reviewReason: string | null;
  review: Review | null;
  validUntil: string;
  createdBy: string;
  createdAt: string;
  policyId: number | null;
}

export interface NewQuote {
  businessName: string;
  businessType: BusinessType;
  insuredValue: number;
  startDate: string;
}
