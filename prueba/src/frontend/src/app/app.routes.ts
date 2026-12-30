import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'quotes/new' },
  {
    path: 'quotes/new',
    loadComponent: () => import('./quotes/quote-form').then((m) => m.QuoteForm),
  },
  {
    path: 'quotes/:id',
    loadComponent: () => import('./quotes/quote-detail').then((m) => m.QuoteDetail),
  },
  {
    path: 'policies/:id',
    loadComponent: () => import('./policies/policy-detail').then((m) => m.PolicyDetail),
  },
  { path: '**', redirectTo: 'quotes/new' },
];
