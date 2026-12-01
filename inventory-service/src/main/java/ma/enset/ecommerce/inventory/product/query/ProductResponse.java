package ma.enset.ecommerce.inventory.product.query;

import ma.enset.ecommerce.inventory.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        UUID categoryId,
        String categoryName,
        String name,
        BigDecimal price,
        int stockQuantity,
        ProductStatus status
) {
}
