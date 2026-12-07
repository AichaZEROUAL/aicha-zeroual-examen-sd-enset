package ma.uca.ebank.beneficiaryservice.command.controllers;

import ma.uca.ebank.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.command.commands.DeleteBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<Map<String, String>> create(@Valid @RequestBody BeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        return commandGateway.send(new CreateBeneficiaryCommand(
                        id, request.nom(), request.prenom(), request.rib(), request.type()))
                .thenApply(result -> Map.of("id", id));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<ResponseEntity<Void>> update(@PathVariable String id,
            @Valid @RequestBody BeneficiaryRequest request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                        id, request.nom(), request.prenom(), request.rib(), request.type()))
                .thenApply(result -> ResponseEntity.noContent().build());
    }

    @DeleteMapping("/delete/{id}")
    public CompletableFuture<ResponseEntity<Void>> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id))
                .thenApply(result -> ResponseEntity.noContent().build());
    }
}
