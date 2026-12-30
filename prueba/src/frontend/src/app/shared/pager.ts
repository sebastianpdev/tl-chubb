import { Component, input, output } from '@angular/core';
import { Page } from './page';

@Component({
  selector: 'app-pager',
  template: `
    <p>
      <button type="button" [disabled]="page().page === 0" (click)="go.emit(page().page - 1)">
        Previous
      </button>
      Page {{ page().page + 1 }} of {{ page().totalPages }} ({{ page().totalItems }} results)
      <button
        type="button"
        [disabled]="page().page + 1 >= page().totalPages"
        (click)="go.emit(page().page + 1)"
      >
        Next
      </button>
    </p>
  `,
})
export class Pager {
  readonly page = input.required<Page<unknown>>();
  readonly go = output<number>();
}
