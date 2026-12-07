package ma.uca.ebank.beneficiaryservice.query.handlers;

import ma.uca.ebank.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryDeletedEvent;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import ma.uca.ebank.beneficiaryservice.query.entities.Beneficiary;
import ma.uca.ebank.beneficiaryservice.query.queries.BeneficiaryListResponse;
import ma.uca.ebank.commonapi.BeneficiaryResponse;
import ma.uca.ebank.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.uca.ebank.commonapi.GetBeneficiaryByIdQuery;
import ma.uca.ebank.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Cote lecture : met a jour la base H2 et repond aux requetes. */
@Component
@ProcessingGroup("beneficiary-projection")
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        repository.deleteById(event.id());
    }

    @QueryHandler
    public BeneficiaryListResponse handle(GetAllBeneficiariesQuery query) {
        return new BeneficiaryListResponse(repository.findAll().stream().map(this::toResponse).toList());
    }

    @QueryHandler
    public BeneficiaryResponse handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id()).map(this::toResponse).orElse(null);
    }

    private BeneficiaryResponse toResponse(Beneficiary beneficiary) {
        return new BeneficiaryResponse(beneficiary.getId(), beneficiary.getNom(), beneficiary.getPrenom(),
                beneficiary.getRib(), beneficiary.getType().name());
    }
}
