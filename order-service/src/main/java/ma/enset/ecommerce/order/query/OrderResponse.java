package ma.enset.ecommerce.order.query;

import ma.enset.ecommerce.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        LocalDateTime orderDate,
        LocalDateTime deliveryDate,
        String deliveryAddress,
        OrderStatus status,
        BigDecimal total,
        List<OrderLineResponse> lines
) {
}
