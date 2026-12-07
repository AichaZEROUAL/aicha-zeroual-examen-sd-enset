import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { API_URL } from '../../api';
import { Transfer } from '../../models';
import { Transfers } from './transfers';

describe('Transfers', () => {
  let fixture: ComponentFixture<Transfers>;
  let http: HttpTestingController;

  const transfer = (id: string, status: Transfer['status']): Transfer => ({
    id, status, beneficiaryId: 'b1', ribSource: '1', montant: 500, description: 'Loyer',
    date: '2026-12-07T10:00:00Z', type: 'NORMAL',
  });

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Transfers],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(Transfers);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne(`${API_URL}/beneficiaries/queries/all`).flush([]);
  });

  it('propose les actions seulement pour un virement en attente', async () => {
    http.expectOne(`${API_URL}/transfers/queries/all`)
      .flush([transfer('1', 'PENDING'), transfer('2', 'EXECUTED')]);
    await fixture.whenStable();

    const rows = fixture.nativeElement.querySelectorAll('tbody tr');
    expect(rows[0].querySelectorAll('button').length).toBe(3);
    expect(rows[1].querySelectorAll('button').length).toBe(0);
  });

  it("affiche l'erreur renvoyée par le backend", async () => {
    http.expectOne(`${API_URL}/transfers/queries/all`).flush([]);

    fixture.componentInstance.create();
    http.expectOne(`${API_URL}/transfers/commands/create`)
      .flush({ error: 'Solde insuffisant' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('.alert').textContent).toContain('Solde insuffisant');
  });
});
