package ma.uca.ebank.beneficiaryservice.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {
}
