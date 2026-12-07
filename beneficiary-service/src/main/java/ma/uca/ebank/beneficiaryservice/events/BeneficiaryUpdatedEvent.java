package ma.uca.ebank.beneficiaryservice.events;

import ma.uca.ebank.beneficiaryservice.enums.PersonType;

public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {
}
