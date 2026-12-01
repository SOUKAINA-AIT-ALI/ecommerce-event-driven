package ma.enset.ecommerce.customer.domain;

import ma.enset.ecommerce.customer.command.CreateCustomerCommand;
import ma.enset.ecommerce.customer.command.UpdateCustomerCommand;
import ma.enset.ecommerce.customer.event.CustomerCreatedEvent;
import ma.enset.ecommerce.customer.event.CustomerUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class CustomerAggregateTest {
    private static final UUID CUSTOMER_ID = UUID.fromString("5731beb0-7507-47bd-a43d-cca78a3a657d");

    @Test
    void createsCustomerAndEmitsCustomerCreatedEvent() {
        FixtureConfiguration<CustomerAggregate> fixture = new AggregateTestFixture<>(CustomerAggregate.class);

        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand(
                        CUSTOMER_ID, "Amina El Idrissi", "Casablanca", "amina@example.ma", "+212600000001"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CustomerCreatedEvent(
                        CUSTOMER_ID, "Amina El Idrissi", "Casablanca", "amina@example.ma", "+212600000001"));
    }

    @Test
    void updatesCustomerAndEmitsCustomerUpdatedEvent() {
        FixtureConfiguration<CustomerAggregate> fixture = new AggregateTestFixture<>(CustomerAggregate.class);

        fixture.given(new CustomerCreatedEvent(
                        CUSTOMER_ID, "Amina El Idrissi", "Casablanca", "amina@example.ma", "+212600000001"))
                .when(new UpdateCustomerCommand(
                        CUSTOMER_ID, "Amina El Idrissi", "Rabat", "amina@example.ma", "+212600000001"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CustomerUpdatedEvent(
                        CUSTOMER_ID, "Amina El Idrissi", "Rabat", "amina@example.ma", "+212600000001"));
    }

    @Test
    void rejectsCustomerWithoutName() {
        FixtureConfiguration<CustomerAggregate> fixture = new AggregateTestFixture<>(CustomerAggregate.class);

        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand(
                        CUSTOMER_ID, " ", "Casablanca", "amina@example.ma", "+212600000001"))
                .expectException(IllegalArgumentException.class);
    }
}
