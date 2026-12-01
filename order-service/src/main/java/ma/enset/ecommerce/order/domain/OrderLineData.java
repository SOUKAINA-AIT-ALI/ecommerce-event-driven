package ma.enset.ecommerce.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderLineData(
        UUID id,
        UUID productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discountPercent
) {
}
