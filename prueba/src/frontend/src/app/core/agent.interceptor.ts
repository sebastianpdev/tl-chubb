import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AgentService } from './agent.service';

export const agentInterceptor: HttpInterceptorFn = (request, next) => {
  const name = inject(AgentService).name();
  if (request.method === 'GET' || !name) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { 'X-Agent-Name': encodeURIComponent(name) } }));
};
