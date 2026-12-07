package ma.uca.ebank.beneficiaryservice.query.controllers;

import ma.uca.ebank.beneficiaryservice.query.queries.BeneficiaryListResponse;
import ma.uca.ebank.beneficiaryservice.query.queries.BeneficiaryResponse;
import ma.uca.ebank.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.uca.ebank.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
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
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<BeneficiaryResponse>> findAll() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                        ResponseTypes.instanceOf(BeneficiaryListResponse.class))
                .thenApply(BeneficiaryListResponse::beneficiaries);
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<BeneficiaryResponse>> findById(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                        ResponseTypes.instanceOf(BeneficiaryResponse.class))
                .thenApply(response -> response == null
                        ? ResponseEntity.notFound().build()
                        : ResponseEntity.ok(response));
    }
}
