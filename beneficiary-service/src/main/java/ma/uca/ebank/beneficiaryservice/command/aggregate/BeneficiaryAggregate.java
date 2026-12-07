package ma.uca.ebank.beneficiaryservice.command.aggregate;

import ma.uca.ebank.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.command.commands.DeleteBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryDeletedEvent;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Cote ecriture : verifie les regles metier et publie les evenements.
 * L'etat est reconstruit en rejouant les evenements (Event Sourcing).
 */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    protected BeneficiaryAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        checkRib(command.rib());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(), command.nom(), command.prenom(), command.rib(), command.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        checkRib(command.rib());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                command.id(), command.nom(), command.prenom(), command.rib(), command.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(command.id()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    private void checkRib(String rib) {
        if (!isRibValid(rib)) {
            throw new IllegalArgumentException("RIB invalide : 24 chiffres attendus");
        }
    }

    /** Simule la reponse du service REST charge de valider le RIB. */
    private boolean isRibValid(String rib) {
        return rib != null && rib.matches("\\d{24}");
    }
}
