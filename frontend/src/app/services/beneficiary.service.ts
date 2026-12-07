import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api';
import { Beneficiary, BeneficiaryRequest } from '../models';

@Injectable({ providedIn: 'root' })
export class BeneficiaryService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/beneficiaries`;

  findAll(): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.url}/queries/all`);
  }

  create(request: BeneficiaryRequest): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(`${this.url}/commands/create`, request);
  }

  update(id: string, request: BeneficiaryRequest): Observable<void> {
    return this.http.put<void>(`${this.url}/commands/update/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/commands/delete/${id}`);
  }
}
