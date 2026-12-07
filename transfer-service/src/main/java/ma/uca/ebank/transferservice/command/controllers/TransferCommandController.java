package ma.uca.ebank.transferservice.command.controllers;

import ma.uca.ebank.transferservice.command.commands.CreateTransferCommand;
import ma.uca.ebank.transferservice.command.commands.UpdateTransferStatusCommand;
import jakarta.validation.Valid;
import ma.uca.ebank.commonapi.BeneficiaryResponse;
import ma.uca.ebank.commonapi.GetBeneficiaryByIdQuery;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    private final QueryGateway queryGateway;

    public TransferCommandController(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<Map<String, String>> create(@Valid @RequestBody TransferRequest request) {
        String id = UUID.randomUUID().toString();
        // Le beneficiaire est demande au beneficiary-service par le Query Bus avant de creer le virement
        return queryGateway.query(new GetBeneficiaryByIdQuery(request.beneficiaryId()),
                        ResponseTypes.instanceOf(BeneficiaryResponse.class))
                .thenCompose(beneficiary -> {
                    if (beneficiary == null) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Beneficiaire introuvable");
                    }
                    return commandGateway.send(new CreateTransferCommand(id, request.beneficiaryId(),
                            request.ribSource(), request.montant(), request.description(), request.type()));
                })
                .thenApply(result -> Map.of("id", id));
    }

    @PutMapping("/status/{id}")
    public CompletableFuture<ResponseEntity<Void>> updateStatus(@PathVariable String id,
            @Valid @RequestBody TransferStatusRequest request) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, request.status()))
                .thenApply(result -> ResponseEntity.noContent().build());
    }
}
