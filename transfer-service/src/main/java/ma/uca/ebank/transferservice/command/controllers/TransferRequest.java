package ma.uca.ebank.transferservice.command.controllers;

import ma.uca.ebank.transferservice.enums.TransferType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(@NotBlank String beneficiaryId, @NotBlank String ribSource,
        @NotNull BigDecimal montant, String description, @NotNull TransferType type) {
}
