package ma.enset.ecommerce.order.event;

import ma.enset.ecommerce.order.domain.OrderLineData;

import java.util.UUID;

public record OrderLineAddedEvent(UUID orderId, OrderLineData line) {
}
