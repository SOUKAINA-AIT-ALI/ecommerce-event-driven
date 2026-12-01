package ma.enset.ecommerce.customer.domain;

import ma.enset.ecommerce.customer.command.CreateCustomerCommand;
import ma.enset.ecommerce.customer.command.UpdateCustomerCommand;
import ma.enset.ecommerce.customer.event.CustomerCreatedEvent;
import ma.enset.ecommerce.customer.event.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier
    private UUID customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    protected CustomerAggregate() {
        // Constructed by Axon while replaying the event stream.
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.customerId() == null) {
            throw new IllegalArgumentException("Customer identifier must not be null");
        }
        validateDetails(command.name(), command.address(), command.email(), command.phone());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.customerId(), command.name(), command.address(), command.email(), command.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        if (!customerId.equals(command.customerId())) {
            throw new IllegalArgumentException("Customer identifier does not match the aggregate");
        }
        validateDetails(command.name(), command.address(), command.email(), command.phone());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                customerId, command.name(), command.address(), command.email(), command.phone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        customerId = event.customerId();
        applyDetails(event.name(), event.address(), event.email(), event.phone());
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        applyDetails(event.name(), event.address(), event.email(), event.phone());
    }

    private void applyDetails(String name, String address, String email, String phone) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    private static void validateDetails(String name, String address, String email, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Customer address must not be blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Customer email must not be blank");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Customer phone must not be blank");
        }
    }
}
