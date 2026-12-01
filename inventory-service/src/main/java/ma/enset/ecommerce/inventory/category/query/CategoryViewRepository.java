package ma.enset.ecommerce.inventory.category.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryViewRepository extends JpaRepository<CategoryView, UUID> {
}
