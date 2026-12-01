package ma.enset.ecommerce.order.command;

import ma.enset.ecommerce.order.domain.OrderStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record ChangeOrderStatusCommand(
        @TargetAggregateIdentifier UUID orderId,
        OrderStatus status
) {
}
