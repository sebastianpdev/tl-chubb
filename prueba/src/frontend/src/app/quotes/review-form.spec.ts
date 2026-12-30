import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ReviewForm } from './review-form';

describe('ReviewForm', () => {
  it('needs a reason and shows why the API refused', async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(ReviewForm);
    fixture.componentRef.setInput('quoteId', 7);
    const http = TestBed.inject(HttpTestingController);

    fixture.componentInstance.decide('APPROVE');
    http.expectNone('/api/quotes/7/review');

    fixture.componentInstance.form.setValue({ reason: 'Checked' });
    fixture.componentInstance.decide('APPROVE');
    http
      .expectOne('/api/quotes/7/review')
      .flush(
        { code: 'REVIEWER_IS_CREATOR', detail: 'A different agent must review this quote.' },
        { status: 422, statusText: 'Unprocessable Content' },
      );
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('A different agent');
  });
});
