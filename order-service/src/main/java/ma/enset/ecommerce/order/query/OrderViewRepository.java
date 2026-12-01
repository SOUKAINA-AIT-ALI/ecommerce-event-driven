package ma.enset.ecommerce.order.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderViewRepository extends JpaRepository<OrderView, UUID> {
}
