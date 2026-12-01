package ma.enset.ecommerce.inventory.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import ma.enset.ecommerce.inventory.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotNull UUID categoryId,
        @NotBlank String name,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @PositiveOrZero int stockQuantity,
        @NotNull ProductStatus status
) {
}
