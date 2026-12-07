package ma.uca.ebank.transferservice;

import ma.uca.ebank.transferservice.command.aggregate.TransferAggregate;
import ma.uca.ebank.transferservice.command.commands.CreateTransferCommand;
import ma.uca.ebank.transferservice.command.commands.UpdateTransferStatusCommand;
import ma.uca.ebank.transferservice.enums.TransferStatus;
import ma.uca.ebank.transferservice.enums.TransferType;
import ma.uca.ebank.transferservice.events.TransferCreatedEvent;
import ma.uca.ebank.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

class TransferAggregateTest {

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
        fixture.registerIgnoredField(TransferCreatedEvent.class, "date");
    }

    @Test
    void shouldCreatePendingTransfer() {
        fixture.givenNoPriorActivity()
                .when(create(500))
                .expectEvents(created(500));
    }

    @Test
    void shouldRejectAmountOfExactly100() {
        fixture.givenNoPriorActivity()
                .when(create(100))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectInsufficientBalance() {
        fixture.givenNoPriorActivity()
                .when(create(20_000))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void shouldExecutePendingTransfer() {
        fixture.given(created(500))
                .when(new UpdateTransferStatusCommand("t1", TransferStatus.EXECUTED))
                .expectEvents(new TransferStatusUpdatedEvent("t1", TransferStatus.EXECUTED));
    }

    @Test
    void shouldNotCancelExecutedTransfer() {
        fixture.given(created(500), new TransferStatusUpdatedEvent("t1", TransferStatus.EXECUTED))
                .when(new UpdateTransferStatusCommand("t1", TransferStatus.CANCELED))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    private CreateTransferCommand create(int montant) {
        return new CreateTransferCommand("t1", "b1", "007780000123456789012345", BigDecimal.valueOf(montant),
                "Loyer", TransferType.NORMAL);
    }

    private TransferCreatedEvent created(int montant) {
        return new TransferCreatedEvent("t1", "b1", "007780000123456789012345", BigDecimal.valueOf(montant),
                "Loyer", Instant.now(), TransferType.NORMAL, TransferStatus.PENDING);
    }
}
