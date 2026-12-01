package ma.enset.ecommerce.inventory.product.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductViewRepository extends JpaRepository<ProductView, UUID> {
    List<ProductView> findByCategoryId(UUID categoryId);
}
