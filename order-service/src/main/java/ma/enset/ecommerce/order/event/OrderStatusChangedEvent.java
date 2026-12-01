package ma.enset.ecommerce.order.event;

import ma.enset.ecommerce.order.domain.OrderStatus;

import java.util.UUID;

public record OrderStatusChangedEvent(UUID orderId, OrderStatus status) {
}
