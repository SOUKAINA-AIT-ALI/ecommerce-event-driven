package ma.enset.ecommerce.order.query;

import java.util.List;

public record OrderListResponse(List<OrderResponse> orders) {
}
