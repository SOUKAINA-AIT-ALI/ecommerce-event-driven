package ma.enset.ecommerce.customer.event;

import java.util.UUID;

public record CustomerUpdatedEvent(
        UUID customerId,
        String name,
        String address,
        String email,
        String phone
) {
}
