package ma.uca.ebank.beneficiaryservice;

import ma.uca.ebank.beneficiaryservice.command.aggregate.BeneficiaryAggregate;
import ma.uca.ebank.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.command.commands.DeleteBeneficiaryCommand;
import ma.uca.ebank.beneficiaryservice.enums.PersonType;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.uca.ebank.beneficiaryservice.events.BeneficiaryDeletedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {

    private static final String RIB = "007780000123456789012345";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void shouldCreateBeneficiaryWithValidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB, PersonType.PHYSIQUE));
    }

    @Test
    void shouldRejectInvalidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", "123", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void shouldDeleteExistingBeneficiary() {
        fixture.given(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB, PersonType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand("b1"))
                .expectEvents(new BeneficiaryDeletedEvent("b1"))
                .expectMarkedDeleted();
    }
}
