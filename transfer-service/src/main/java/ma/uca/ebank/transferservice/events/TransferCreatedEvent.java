package ma.uca.ebank.transferservice.events;

import ma.uca.ebank.transferservice.enums.TransferStatus;
import ma.uca.ebank.transferservice.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(String id, String beneficiaryId, String ribSource, BigDecimal montant,
        String description, Instant date, TransferType type, TransferStatus status) {
}
