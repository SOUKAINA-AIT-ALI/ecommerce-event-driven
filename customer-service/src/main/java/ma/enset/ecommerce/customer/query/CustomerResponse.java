package ma.enset.ecommerce.customer.query;

import java.util.UUID;

public record CustomerResponse(
        UUID id,
        String name,
        String address,
        String email,
        String phone
) {
}
