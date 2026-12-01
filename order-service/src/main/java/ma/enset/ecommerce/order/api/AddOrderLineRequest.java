package ma.enset.ecommerce.order.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record AddOrderLineRequest(
        @NotNull UUID productId,
        @Positive int quantity,
        @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal discountPercent
) {
}
