package ma.uca.ebank.transferservice.query.queries;

import ma.uca.ebank.transferservice.enums.TransferStatus;
import ma.uca.ebank.transferservice.enums.TransferType;
import ma.uca.ebank.transferservice.query.entities.Transfer;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(String id, String beneficiaryId, String ribSource, BigDecimal montant,
        String description, Instant date, TransferType type, TransferStatus status) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(transfer.getId(), transfer.getBeneficiaryId(), transfer.getRibSource(),
                transfer.getMontant(), transfer.getDescription(), transfer.getDate(), transfer.getType(),
                transfer.getStatus());
    }
}
