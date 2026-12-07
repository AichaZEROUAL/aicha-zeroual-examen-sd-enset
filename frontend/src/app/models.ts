export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANT';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface BeneficiaryRequest {
  nom: string;
  prenom: string;
  rib: string;
  type: PersonType;
}

export interface Beneficiary extends BeneficiaryRequest {
  id: string;
}

export interface TransferRequest {
  beneficiaryId: string;
  ribSource: string;
  montant: number | null;
  description: string;
  type: TransferType;
}

export interface Transfer extends TransferRequest {
  id: string;
  date: string;
  status: TransferStatus;
}

export interface ChatResponse {
  question: string;
  answer: string;
}
