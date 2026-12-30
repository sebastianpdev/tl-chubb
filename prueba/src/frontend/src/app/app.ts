import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AgentService } from './core/agent.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  template: `
    <header>
      <strong>Northgate Cover</strong>
      <nav>
        <a routerLink="/quotes/new">New quote</a>
        <a routerLink="/quotes/review">Reviews</a>
        <a routerLink="/policies">Policies</a>
      </nav>
      <label>
        Agent name
        <input #name [value]="agent.name()" (change)="agent.setName(name.value)" maxlength="50" />
      </label>
    </header>
    <main><router-outlet /></main>
  `,
})
export class App {
  protected readonly agent = inject(AgentService);
}
