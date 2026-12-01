package ma.enset.ecommerce.order.api;

import jakarta.validation.constraints.NotNull;
import ma.enset.ecommerce.order.domain.OrderStatus;

public record ChangeOrderStatusRequest(@NotNull OrderStatus status) {
}
