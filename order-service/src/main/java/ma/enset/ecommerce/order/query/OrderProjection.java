package ma.enset.ecommerce.order.query;

import ma.enset.ecommerce.order.domain.OrderLineData;
import ma.enset.ecommerce.order.event.OrderCreatedEvent;
import ma.enset.ecommerce.order.event.OrderLineAddedEvent;
import ma.enset.ecommerce.order.event.OrderStatusChangedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class OrderProjection {
    private final OrderViewRepository orderRepository;
    private final OrderLineViewRepository lineRepository;

    public OrderProjection(OrderViewRepository orderRepository, OrderLineViewRepository lineRepository) {
        this.orderRepository = orderRepository;
        this.lineRepository = lineRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        BigDecimal total = event.lines().stream().map(OrderProjection::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        orderRepository.save(new OrderView(event.orderId(), event.customerId(), event.orderDate(),
                event.deliveryDate(), event.deliveryAddress(), event.status(), total));
        event.lines().forEach(line -> lineRepository.save(toView(event.orderId(), line)));
    }

    @EventHandler
    public void on(OrderLineAddedEvent event) {
        lineRepository.save(toView(event.orderId(), event.line()));
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.changeTotal(order.getTotal().add(lineTotal(event.line())));
            orderRepository.save(order);
        });
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.changeStatus(event.status());
            orderRepository.save(order);
        });
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public Optional<OrderResponse> handle(FindOrderByIdQuery query) {
        return orderRepository.findById(query.orderId()).map(this::toResponse);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public OrderListResponse handle(FindAllOrdersQuery query) {
        List<OrderResponse> orders = orderRepository.findAll().stream()
                .sorted(Comparator.comparing(OrderView::getOrderDate).reversed())
                .map(this::toResponse)
                .toList();
        return new OrderListResponse(orders);
    }

    private OrderResponse toResponse(OrderView order) {
        List<OrderLineResponse> lines = lineRepository.findByOrderId(order.getId()).stream()
                .sorted(Comparator.comparing(OrderLineView::getId))
                .map(OrderLineView::toResponse)
                .toList();
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getOrderDate(),
                order.getDeliveryDate(), order.getDeliveryAddress(), order.getStatus(), order.getTotal(), lines);
    }

    private static OrderLineView toView(UUID orderId, OrderLineData line) {
        return new OrderLineView(line.id(), orderId, line.productId(), line.quantity(), line.unitPrice(),
                line.discountPercent(), lineTotal(line));
    }

    private static BigDecimal lineTotal(OrderLineData line) {
        BigDecimal netUnitPrice = line.unitPrice().multiply(
                BigDecimal.ONE.subtract(line.discountPercent().movePointLeft(2)));
        return netUnitPrice.multiply(BigDecimal.valueOf(line.quantity())).setScale(2, RoundingMode.HALF_UP);
    }
}
