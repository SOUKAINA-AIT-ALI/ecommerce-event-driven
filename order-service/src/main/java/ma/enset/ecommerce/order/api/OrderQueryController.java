package ma.enset.ecommerce.order.api;

import ma.enset.ecommerce.order.query.FindAllOrdersQuery;
import ma.enset.ecommerce.order.query.FindOrderByIdQuery;
import ma.enset.ecommerce.order.query.OrderListResponse;
import ma.enset.ecommerce.order.query.OrderResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {
    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable("id") UUID id) {
        Optional<OrderResponse> order = queryGateway.query(
                new FindOrderByIdQuery(id), ResponseTypes.optionalInstanceOf(OrderResponse.class)).join();
        return order.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @GetMapping
    public List<OrderResponse> findAll() {
        return queryGateway.query(new FindAllOrdersQuery(), ResponseTypes.instanceOf(OrderListResponse.class))
                .join().orders();
    }
}
