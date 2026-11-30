package ma.enset.ecommerce.customer.command;

import java.util.UUID;

public record CreateCustomerCommand(
        UUID customerId,
        String name,
        String address,
        String email,
        String phone
) {
}
