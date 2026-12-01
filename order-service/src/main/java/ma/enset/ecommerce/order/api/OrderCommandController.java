package ma.enset.ecommerce.order.api;

import jakarta.validation.Valid;
import ma.enset.ecommerce.order.command.AddOrderLineCommand;
import ma.enset.ecommerce.order.command.ChangeOrderStatusCommand;
import ma.enset.ecommerce.order.command.CreateOrderCommand;
import ma.enset.ecommerce.order.domain.OrderLineData;
import ma.enset.ecommerce.order.domain.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderCommandController {
    private final CommandGateway commandGateway;

    public OrderCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<UUID> create(@RequestBody @Valid OrderRequest request) {
        UUID orderId = UUID.randomUUID();
        List<OrderLineData> lines = request.lines().stream().map(this::toLineData).toList();
        commandGateway.sendAndWait(new CreateOrderCommand(orderId, request.customerId(), LocalDateTime.now(),
                request.deliveryDate(), request.deliveryAddress(), lines));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(orderId).toUri();
        return ResponseEntity.created(location).body(orderId);
    }

    @PostMapping("/{id}/lines")
    public ResponseEntity<Void> addLine(@PathVariable("id") UUID orderId,
                                        @RequestBody @Valid AddOrderLineRequest request) {
        commandGateway.sendAndWait(new AddOrderLineCommand(orderId, toLineData(request)));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable("id") UUID orderId,
                                             @RequestBody @Valid ChangeOrderStatusRequest request) {
        commandGateway.sendAndWait(new ChangeOrderStatusCommand(orderId, request.status()));
        return ResponseEntity.noContent().build();
    }

    private OrderLineData toLineData(OrderRequest.OrderLineRequest line) {
        return new OrderLineData(UUID.randomUUID(), line.productId(), line.quantity(), line.unitPrice(),
                line.discountPercent());
    }

    private OrderLineData toLineData(AddOrderLineRequest line) {
        return new OrderLineData(UUID.randomUUID(), line.productId(), line.quantity(), line.unitPrice(),
                line.discountPercent());
    }
}
