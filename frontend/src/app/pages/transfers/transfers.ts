import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, delay } from 'rxjs';

import { errorMessage } from '../../api';
import { Beneficiary, Transfer, TransferRequest, TransferStatus } from '../../models';
import { BeneficiaryService } from '../../services/beneficiary.service';
import { TransferService } from '../../services/transfer.service';

@Component({
  selector: 'app-transfers',
  imports: [FormsModule, DatePipe],
  templateUrl: './transfers.html',
})
export class Transfers implements OnInit {
  private readonly transferService = inject(TransferService);
  private readonly beneficiaryService = inject(BeneficiaryService);

  readonly transfers = signal<Transfer[]>([]);
  readonly beneficiaries = signal<Beneficiary[]>([]);
  readonly error = signal('');
  form: TransferRequest = this.emptyForm();

  readonly badges: Record<TransferStatus, string> = {
    PENDING: 'text-bg-warning',
    EXECUTED: 'text-bg-success',
    REJECTED: 'text-bg-danger',
    CANCELED: 'text-bg-secondary',
  };

  ngOnInit(): void {
    this.beneficiaryService.findAll().subscribe({
      next: (list) => this.beneficiaries.set(list),
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
    this.load();
  }

  load(): void {
    this.transferService.findAll().subscribe({
      next: (list) => this.transfers.set(list),
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  create(): void {
    this.run(this.transferService.create(this.form), () => (this.form = this.emptyForm()));
  }

  changeStatus(transfer: Transfer, status: TransferStatus): void {
    this.run(this.transferService.updateStatus(transfer.id, status));
  }

  beneficiaryName(id: string): string {
    const found = this.beneficiaries().find((b) => b.id === id);
    return found ? `${found.prenom} ${found.nom}` : id;
  }

  private run(command: Observable<unknown>, onSuccess: () => void = () => {}): void {
    this.error.set('');
    command.pipe(delay(500)).subscribe({
      next: () => {
        onSuccess();
        this.load();
      },
      error: (e: HttpErrorResponse) => this.error.set(errorMessage(e)),
    });
  }

  private emptyForm(): TransferRequest {
    return { beneficiaryId: '', ribSource: '', montant: null, description: '', type: 'NORMAL' };
  }
}
