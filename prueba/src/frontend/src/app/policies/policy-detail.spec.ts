import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { PolicyDetail } from './policy-detail';
import { PolicyDetails } from './policy.model';

const policy: PolicyDetails = {
  id: 1,
  policyNumber: 'POL-000001',
  businessName: 'Corner Shop',
  businessType: 'RETAIL_SHOP',
  status: 'ACTIVE',
  startDate: '2027-01-15',
  endDate: '2028-01-14',
  premiumInForce: 525,
  quoteId: 1,
  cancellationDate: null,
  versions: [],
  movements: [],
};

describe('PolicyDetail', () => {
  async function render(details: PolicyDetails) {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(PolicyDetail);
    fixture.componentRef.setInput('id', '1');
    await fixture.whenStable();
    TestBed.inject(HttpTestingController).expectOne('/api/policies/1').flush(details);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('offers endorsement and cancellation on an active policy', async () => {
    const page = await render(policy);

    expect(page.querySelector('app-endorsement-form')).not.toBeNull();
    expect(page.querySelector('app-cancellation-form')).not.toBeNull();
  });

  it('offers no changes on a cancelled policy', async () => {
    const page = await render({ ...policy, status: 'CANCELLED', cancellationDate: '2027-02-01' });

    expect(page.querySelector('app-endorsement-form')).toBeNull();
    expect(page.querySelector('app-cancellation-form')).toBeNull();
  });
});
