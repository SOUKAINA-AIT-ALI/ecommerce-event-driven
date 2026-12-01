package ma.enset.ecommerce.inventory.product.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.ecommerce.inventory.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "product_view")
public class ProductView {
    @Id
    private UUID id;
    private UUID categoryId;
    private String name;
    private BigDecimal price;
    private int stockQuantity;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    protected ProductView() {
    }

    public ProductView(UUID id, UUID categoryId, String name, BigDecimal price,
                       int stockQuantity, ProductStatus status) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = status;
    }

    public void update(String name, BigDecimal price, int stockQuantity, ProductStatus status) {
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public ProductStatus getStatus() {
        return status;
    }
}
