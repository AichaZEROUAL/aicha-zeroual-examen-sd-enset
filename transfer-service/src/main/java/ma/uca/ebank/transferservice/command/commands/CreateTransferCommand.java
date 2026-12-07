package ma.uca.ebank.transferservice.command.commands;

import ma.uca.ebank.transferservice.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreateTransferCommand(@TargetAggregateIdentifier String id, String beneficiaryId, String ribSource,
        BigDecimal montant, String description, TransferType type) {
}
