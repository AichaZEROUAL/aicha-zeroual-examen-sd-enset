import { Routes } from '@angular/router';

import { Beneficiaries } from './pages/beneficiaries/beneficiaries';
import { Chat } from './pages/chat/chat';
import { Transfers } from './pages/transfers/transfers';

export const routes: Routes = [
  { path: 'beneficiaries', component: Beneficiaries },
  { path: 'transfers', component: Transfers },
  { path: 'chat', component: Chat },
  { path: '**', redirectTo: 'beneficiaries' },
];
