import { BusinessType } from '../shared/labels';

export type PolicyStatus = 'ACTIVE' | 'CANCELLED' | 'EXPIRED';

export interface PolicyVersion {
  number: number;
  insuredValue: number;
  annualPremium: number;
  effectiveDate: string;
}

export interface PremiumMovement {
  type: 'ISSUE' | 'ENDORSEMENT' | 'CANCELLATION';
  effectiveDate: string;
  amount: number;
  recordedBy: string;
  recordedAt: string;
  reason: string;
}

export interface PolicySummary {
  id: number;
  policyNumber: string;
  businessName: string;
  businessType: BusinessType;
  status: PolicyStatus;
  startDate: string;
  endDate: string;
  premiumInForce: number;
}

export interface PolicySearch {
  q: string;
  status: PolicyStatus | '';
  page: number;
}

export interface PolicyDetails {
  id: number;
  policyNumber: string;
  businessName: string;
  businessType: BusinessType;
  status: PolicyStatus;
  startDate: string;
  endDate: string;
  premiumInForce: number;
  quoteId: number;
  cancellationDate: string | null;
  versions: PolicyVersion[];
  movements: PremiumMovement[];
}

export interface Endorsement {
  insuredValue: number;
  effectiveDate: string;
  reason: string;
}

export interface Cancellation {
  effectiveDate: string;
  reason: string;
}
