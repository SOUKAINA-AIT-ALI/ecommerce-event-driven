package ma.enset.ecommerce.inventory.product.event;

import ma.enset.ecommerce.inventory.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductUpdatedEvent(
        UUID productId,
        String name,
        BigDecimal price,
        int stockQuantity,
        ProductStatus status
) {
}
