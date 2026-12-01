package ma.enset.ecommerce.order.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderLineViewRepository extends JpaRepository<OrderLineView, UUID> {
    List<OrderLineView> findByOrderId(UUID orderId);
}
