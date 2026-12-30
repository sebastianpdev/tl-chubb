import { BusinessType } from '../shared/labels';

export type QuoteStatus = 'READY' | 'PENDING_REVIEW' | 'ISSUED' | 'EXPIRED';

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
