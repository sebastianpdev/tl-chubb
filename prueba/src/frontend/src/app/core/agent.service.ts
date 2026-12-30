import { Injectable, signal } from '@angular/core';

const STORAGE_KEY = 'agentName';

/** The agent's self-declared name (no login), remembered in this browser. */
@Injectable({ providedIn: 'root' })
export class AgentService {
  readonly name = signal(localStorage.getItem(STORAGE_KEY) ?? '');

  setName(name: string): void {
    this.name.set(name.trim());
    localStorage.setItem(STORAGE_KEY, this.name());
  }
}
