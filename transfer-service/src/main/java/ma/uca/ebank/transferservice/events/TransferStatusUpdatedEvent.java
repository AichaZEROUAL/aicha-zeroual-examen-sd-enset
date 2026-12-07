package ma.uca.ebank.transferservice.events;

import ma.uca.ebank.transferservice.enums.TransferStatus;

public record TransferStatusUpdatedEvent(String id, TransferStatus status) {
}
