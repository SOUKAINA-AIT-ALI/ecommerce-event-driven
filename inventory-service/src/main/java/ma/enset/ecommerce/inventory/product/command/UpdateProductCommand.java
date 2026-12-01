package ma.enset.ecommerce.inventory.product.command;

import ma.enset.ecommerce.inventory.product.domain.ProductStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductCommand(
        @TargetAggregateIdentifier UUID productId,
        String name,
        BigDecimal price,
        int stockQuantity,
        ProductStatus status
) {
}
