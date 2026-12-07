import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { API_URL } from '../../api';
import { Beneficiaries } from './beneficiaries';

describe('Beneficiaries', () => {
  it('affiche les bénéficiaires reçus de la passerelle', async () => {
    await TestBed.configureTestingModule({
      imports: [Beneficiaries],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    const fixture = TestBed.createComponent(Beneficiaries);
    fixture.detectChanges();

    TestBed.inject(HttpTestingController)
      .expectOne(`${API_URL}/beneficiaries/queries/all`)
      .flush([{ id: '1', nom: 'Alami', prenom: 'Sara', rib: '007780000123456789012345', type: 'PHYSIQUE' }]);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('tbody').textContent).toContain('Alami');
  });
});
