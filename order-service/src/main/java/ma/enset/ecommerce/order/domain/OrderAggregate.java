package ma.enset.ecommerce.order.domain;

import ma.enset.ecommerce.order.command.AddOrderLineCommand;
import ma.enset.ecommerce.order.command.ChangeOrderStatusCommand;
import ma.enset.ecommerce.order.command.CreateOrderCommand;
import ma.enset.ecommerce.order.event.OrderCreatedEvent;
import ma.enset.ecommerce.order.event.OrderLineAddedEvent;
import ma.enset.ecommerce.order.event.OrderStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier
    private UUID orderId;
    private UUID customerId;
    private LocalDateTime orderDate;
    private LocalDateTime deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineData> lines = new ArrayList<>();

    protected OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        validateOrder(command.orderId(), command.customerId(), command.orderDate(),
                command.deliveryDate(), command.deliveryAddress(), command.lines());
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.orderId(), command.customerId(), command.orderDate(), command.deliveryDate(),
                command.deliveryAddress().trim(), OrderStatus.CREATED, List.copyOf(command.lines())));
    }

    @CommandHandler
    public void handle(AddOrderLineCommand command) {
        if (status != OrderStatus.CREATED && status != OrderStatus.ACTIVATED) {
            throw new IllegalStateException("Order lines can only be added before preparation");
        }
        validateLine(command.line());
        if (lines.stream().anyMatch(line -> line.id().equals(command.line().id()))) {
            throw new IllegalArgumentException("Order line identifier already exists");
        }
        AggregateLifecycle.apply(new OrderLineAddedEvent(orderId, command.line()));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {
        if (command.status() == null || !isAllowedTransition(status, command.status())) {
            throw new IllegalStateException("Invalid order status transition: " + status + " -> " + command.status());
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(orderId, command.status()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        orderId = event.orderId();
        customerId = event.customerId();
        orderDate = event.orderDate();
        deliveryDate = event.deliveryDate();
        deliveryAddress = event.deliveryAddress();
        status = event.status();
        lines = new ArrayList<>(event.lines());
    }

    @EventSourcingHandler
    public void on(OrderLineAddedEvent event) {
        lines.add(event.line());
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        status = event.status();
    }

    private static boolean isAllowedTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case CREATED -> next == OrderStatus.ACTIVATED || next == OrderStatus.ABANDONED;
            case ACTIVATED -> next == OrderStatus.PREPARING || next == OrderStatus.ABANDONED;
            case PREPARING -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case ABANDONED, DELIVERED -> false;
        };
    }

    private static void validateOrder(UUID orderId, UUID customerId, LocalDateTime orderDate,
                                      LocalDateTime deliveryDate, String address, List<OrderLineData> lines) {
        if (orderId == null || customerId == null || orderDate == null || deliveryDate == null
                || deliveryDate.isBefore(orderDate) || address == null || address.isBlank()
                || lines == null || lines.size() < 2) {
            throw new IllegalArgumentException("Order requires ids, dates, delivery address and at least two lines");
        }
        lines.forEach(OrderAggregate::validateLine);
        long distinctIds = lines.stream().map(OrderLineData::id).distinct().count();
        if (distinctIds != lines.size()) {
            throw new IllegalArgumentException("Order line identifiers must be unique");
        }
    }

    private static void validateLine(OrderLineData line) {
        if (line == null || line.id() == null || line.productId() == null || line.quantity() <= 0
                || line.unitPrice() == null || line.unitPrice().signum() < 0
                || line.discountPercent() == null || line.discountPercent().signum() < 0
                || line.discountPercent().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException(
                    "Order line requires ids, positive quantity, non-negative price and a discount from 0 to 100 percent");
        }
    }
}
