package ma.uca.ebank.beneficiaryservice.command.controllers;

import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(@NotBlank String nom, @NotBlank String prenom, @NotBlank String rib,
        @NotNull PersonType type) {
}
