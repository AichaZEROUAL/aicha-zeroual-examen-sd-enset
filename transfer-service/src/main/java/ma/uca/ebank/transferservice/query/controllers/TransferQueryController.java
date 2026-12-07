package ma.uca.ebank.transferservice.query.controllers;

import ma.uca.ebank.transferservice.query.queries.GetAllTransfersQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransferByIdQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.uca.ebank.transferservice.query.queries.TransferListResponse;
import ma.uca.ebank.transferservice.query.queries.TransferResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers/queries")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<TransferResponse>> findAll() {
        return queryGateway.query(new GetAllTransfersQuery(),
                        ResponseTypes.instanceOf(TransferListResponse.class))
                .thenApply(TransferListResponse::transfers);
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<TransferResponse>> findById(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferResponse.class))
                .thenApply(response -> response == null
                        ? ResponseEntity.notFound().build()
                        : ResponseEntity.ok(response));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<TransferResponse>> findByBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                        ResponseTypes.instanceOf(TransferListResponse.class))
                .thenApply(TransferListResponse::transfers);
    }
}
