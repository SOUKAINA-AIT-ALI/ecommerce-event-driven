package ma.enset.ecommerce.analytics;

import ma.enset.ecommerce.common.event.OrderCreatedIntegrationEvent;

import java.math.BigDecimal;

public record OrderWindowAggregate(long orderCount, BigDecimal totalAmount) {
    public static OrderWindowAggregate empty() {
        return new OrderWindowAggregate(0, BigDecimal.ZERO);
    }

    public OrderWindowAggregate add(OrderCreatedIntegrationEvent event) {
        return new OrderWindowAggregate(orderCount + 1, totalAmount.add(event.totalAmount()));
    }
}
