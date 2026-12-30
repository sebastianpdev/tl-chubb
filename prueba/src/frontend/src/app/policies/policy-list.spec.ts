import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PolicyList } from './policy-list';

describe('PolicyList', () => {
  it('loads the first page and says when nothing matches', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(PolicyList);
    await fixture.whenStable();

    TestBed.inject(HttpTestingController)
      .expectOne('/api/policies?q=&page=0')
      .flush({ items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 });
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No policies match');
  });
});
