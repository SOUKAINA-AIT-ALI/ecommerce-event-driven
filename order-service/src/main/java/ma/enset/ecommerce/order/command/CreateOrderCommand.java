package ma.enset.ecommerce.order.command;

import ma.enset.ecommerce.order.domain.OrderLineData;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID orderId,
        UUID customerId,
        LocalDateTime orderDate,
        LocalDateTime deliveryDate,
        String deliveryAddress,
        List<OrderLineData> lines
) {
}
