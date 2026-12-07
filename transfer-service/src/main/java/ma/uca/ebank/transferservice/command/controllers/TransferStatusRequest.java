package ma.uca.ebank.transferservice.command.controllers;

import ma.uca.ebank.transferservice.enums.TransferStatus;
import jakarta.validation.constraints.NotNull;

public record TransferStatusRequest(@NotNull TransferStatus status) {
}
