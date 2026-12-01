package ma.enset.ecommerce.order.command;

import ma.enset.ecommerce.order.domain.OrderLineData;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record AddOrderLineCommand(
        @TargetAggregateIdentifier UUID orderId,
        OrderLineData line
) {
}
