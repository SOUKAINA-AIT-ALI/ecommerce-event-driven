package ma.enset.ecommerce.order.event;

import ma.enset.ecommerce.order.domain.OrderLineData;
import ma.enset.ecommerce.order.domain.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        UUID customerId,
        LocalDateTime orderDate,
        LocalDateTime deliveryDate,
        String deliveryAddress,
        OrderStatus status,
        List<OrderLineData> lines
) {
}
