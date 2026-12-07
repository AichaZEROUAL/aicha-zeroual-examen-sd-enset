import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, delay } from 'rxjs';

import { errorMessage } from '../../api';
import { Beneficiary, BeneficiaryRequest } from '../../models';
import { BeneficiaryService } from '../../services/beneficiary.service';

@Component({
  selector: 'app-beneficiaries',
  imports: [FormsModule],
  templateUrl: './beneficiaries.html',
})
export class Beneficiaries implements OnInit {
  private readonly service = inject(BeneficiaryService);

  readonly beneficiaries = signal<Beneficiary[]>([]);
  readonly error = signal('');
  readonly editedId = signal<string | null>(null);
  form: BeneficiaryRequest = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.service.findAll().subscribe({
      next: (list) => this.beneficiaries.set(list),
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  save(): void {
    const id = this.editedId();
    const request: Observable<unknown> = id
      ? this.service.update(id, this.form)
      : this.service.create(this.form);
    this.run(request, () => this.reset());
  }

  edit(beneficiary: Beneficiary): void {
    const { id, ...values } = beneficiary;
    this.editedId.set(id);
    this.form = values;
  }

  remove(beneficiary: Beneficiary): void {
    if (confirm(`Supprimer ${beneficiary.prenom} ${beneficiary.nom} ?`)) {
      this.run(this.service.delete(beneficiary.id));
    }
  }

  reset(): void {
    this.editedId.set(null);
    this.form = this.emptyForm();
  }

  private run(command: Observable<unknown>, onSuccess: () => void = () => {}): void {
    this.error.set('');
    // le modele de lecture est mis a jour juste apres la commande : on attend un instant avant de relire
    command.pipe(delay(500)).subscribe({
      next: () => {
        onSuccess();
        this.load();
      },
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  private emptyForm(): BeneficiaryRequest {
    return { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  }
}
