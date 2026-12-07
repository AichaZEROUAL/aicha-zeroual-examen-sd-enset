package ma.uca.ebank.transferservice.command.commands;

import ma.uca.ebank.transferservice.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateTransferStatusCommand(@TargetAggregateIdentifier String id, TransferStatus status) {
}
