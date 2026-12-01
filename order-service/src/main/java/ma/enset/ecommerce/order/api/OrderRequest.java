package ma.enset.ecommerce.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderRequest(
        @NotNull UUID customerId,
        @NotNull LocalDateTime deliveryDate,
        @NotBlank String deliveryAddress,
        @NotEmpty @Size(min = 2) List<@Valid OrderLineRequest> lines
) {
    public record OrderLineRequest(
            @NotNull UUID productId,
            @Positive int quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal discountPercent
    ) {
    }
}
