package ma.enset.ecommerce.order.query;

import java.util.UUID;

public record FindOrderByIdQuery(UUID orderId) {
}
