package ma.uca.ebank.transferservice.command.aggregate;

import ma.uca.ebank.transferservice.command.commands.CreateTransferCommand;
import ma.uca.ebank.transferservice.command.commands.UpdateTransferStatusCommand;
import ma.uca.ebank.transferservice.enums.TransferStatus;
import ma.uca.ebank.transferservice.events.TransferCreatedEvent;
import ma.uca.ebank.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Cote ecriture : verifie les regles metier d'un virement et controle ses changements d'etat.
 */
@Aggregate
public class TransferAggregate {

    private static final BigDecimal MONTANT_MINIMUM = BigDecimal.valueOf(100);
    private static final BigDecimal SOLDE_SIMULE = BigDecimal.valueOf(10_000);

    @AggregateIdentifier
    private String id;
    private TransferStatus status;

    protected TransferAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.montant().compareTo(MONTANT_MINIMUM) <= 0) {
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a 100 DH");
        }
        if (!hasSufficientBalance(command.ribSource(), command.montant())) {
            throw new IllegalArgumentException("Solde insuffisant");
        }
        AggregateLifecycle.apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(),
                command.ribSource(), command.montant(), command.description(), Instant.now(), command.type(),
                TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (!isTransitionAllowed(status, command.status())) {
            throw new IllegalStateException("Transition interdite : " + status + " vers " + command.status());
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(command.id(), command.status()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.status();
    }

    /** Simule la verification du solde du compte source (10 000 DH disponibles). */
    private boolean hasSufficientBalance(String rib, BigDecimal montant) {
        return montant.compareTo(SOLDE_SIMULE) <= 0;
    }

    /** Seul un virement en attente change d'etat ; les autres etats sont finaux. */
    private boolean isTransitionAllowed(TransferStatus from, TransferStatus to) {
        return from == TransferStatus.PENDING && to != TransferStatus.PENDING;
    }
}
