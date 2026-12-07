package ma.uca.ebank.beneficiaryservice.query.queries;

import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import ma.uca.ebank.beneficiaryservice.query.entities.Beneficiary;

public record BeneficiaryResponse(String id, String nom, String prenom, String rib, PersonType type) {

    public static BeneficiaryResponse from(Beneficiary beneficiary) {
        return new BeneficiaryResponse(beneficiary.getId(), beneficiary.getNom(), beneficiary.getPrenom(),
                beneficiary.getRib(), beneficiary.getType());
    }
}
