package ma.uca.ebank.transferservice.query.handlers;

import ma.uca.ebank.transferservice.events.TransferCreatedEvent;
import ma.uca.ebank.transferservice.events.TransferStatusUpdatedEvent;
import ma.uca.ebank.transferservice.query.entities.Transfer;
import ma.uca.ebank.transferservice.query.queries.GetAllTransfersQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransferByIdQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.uca.ebank.transferservice.query.queries.TransferListResponse;
import ma.uca.ebank.transferservice.query.queries.TransferResponse;
import ma.uca.ebank.transferservice.query.repositories.TransferRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/** Cote lecture : met a jour la base H2 et repond aux requetes. */
@Component
@ProcessingGroup("transfer-projection")
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        repository.save(new Transfer(event.id(), event.beneficiaryId(), event.ribSource(), event.montant(),
                event.description(), event.date(), event.type(), event.status()));
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        repository.findById(event.id()).ifPresent(transfer -> {
            transfer.setStatus(event.status());
            repository.save(transfer);
        });
    }

    @QueryHandler
    public TransferListResponse handle(GetAllTransfersQuery query) {
        return toList(repository.findAll());
    }

    @QueryHandler
    public TransferResponse handle(GetTransferByIdQuery query) {
        return repository.findById(query.id()).map(TransferResponse::from).orElse(null);
    }

    @QueryHandler
    public TransferListResponse handle(GetTransfersByBeneficiaryQuery query) {
        return toList(repository.findByBeneficiaryId(query.beneficiaryId()));
    }

    private TransferListResponse toList(List<Transfer> transfers) {
        return new TransferListResponse(transfers.stream().map(TransferResponse::from).toList());
    }
}
