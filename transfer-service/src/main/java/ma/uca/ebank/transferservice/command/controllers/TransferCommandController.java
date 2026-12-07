package ma.uca.ebank.transferservice.command.controllers;

import ma.uca.ebank.transferservice.command.commands.CreateTransferCommand;
import ma.uca.ebank.transferservice.command.commands.UpdateTransferStatusCommand;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<Map<String, String>> create(@Valid @RequestBody TransferRequest request) {
        String id = UUID.randomUUID().toString();
        return commandGateway.send(new CreateTransferCommand(id, request.beneficiaryId(), request.ribSource(),
                        request.montant(), request.description(), request.type()))
                .thenApply(result -> Map.of("id", id));
    }

    @PutMapping("/status/{id}")
    public CompletableFuture<ResponseEntity<Void>> updateStatus(@PathVariable String id,
            @Valid @RequestBody TransferStatusRequest request) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, request.status()))
                .thenApply(result -> ResponseEntity.noContent().build());
    }
}
