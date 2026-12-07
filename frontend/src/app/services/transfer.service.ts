import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api';
import { Transfer, TransferRequest, TransferStatus } from '../models';

@Injectable({ providedIn: 'root' })
export class TransferService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/transfers`;

  findAll(): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.url}/queries/all`);
  }

  create(request: TransferRequest): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(`${this.url}/commands/create`, request);
  }

  updateStatus(id: string, status: TransferStatus): Observable<void> {
    return this.http.put<void>(`${this.url}/commands/status/${id}`, { status });
  }
}
