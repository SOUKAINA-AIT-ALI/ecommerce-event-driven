package ma.enset.ecommerce.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderCreatedIntegrationEvent(
        UUID orderId,
        UUID customerId,
        LocalDateTime createdAt,
        BigDecimal totalAmount
) {
}
