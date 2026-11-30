package ma.enset.ecommerce.customer.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateCustomerCommand(
        @TargetAggregateIdentifier UUID customerId,
        String name,
        String address,
        String email,
        String phone
) {
}
