package ma.uca.ebank.beneficiaryservice.command.commands;

import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom,
        String rib, PersonType type) {
}
