import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { agentInterceptor } from '../core/agent.interceptor';
import { AgentService } from '../core/agent.service';
import { QuoteForm } from './quote-form';

describe('QuoteForm', () => {
  async function setup() {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([agentInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    TestBed.inject(AgentService).setName('Ana Pérez');
    const fixture = TestBed.createComponent(QuoteForm);
    await fixture.whenStable();
    return { fixture, http: TestBed.inject(HttpTestingController) };
  }

  const valid = { businessName: 'Cafe Sol', insuredValue: 250000, startDate: '2027-01-15' };

  it('does not call the API while the form is invalid', async () => {
    const { fixture, http } = await setup();

    fixture.componentInstance.submit();

    http.expectNone('/api/quotes');
  });

  it('sends the agent name and shows API field errors next to the field', async () => {
    const { fixture, http } = await setup();
    fixture.componentInstance.form.patchValue(valid);
    fixture.componentInstance.submit();

    const request = http.expectOne('/api/quotes');
    expect(request.request.headers.get('X-Agent-Name')).toBe('Ana%20P%C3%A9rez');
    request.flush(
      {
        code: 'VALIDATION_FAILED',
        detail: 'Some fields are invalid.',
        errors: [{ field: 'startDate', message: 'is not allowed' }],
      },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Start date is not allowed.');
    expect(text).toContain('Some fields are invalid.');
  });
});
