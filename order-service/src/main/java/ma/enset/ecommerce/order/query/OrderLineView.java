package ma.enset.ecommerce.order.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_line_view")
public class OrderLineView {
    @Id
    private UUID id;
    private UUID orderId;
    private UUID productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountPercent;
    private BigDecimal lineTotal;

    protected OrderLineView() {
    }

    public OrderLineView(UUID id, UUID orderId, UUID productId, int quantity,
                         BigDecimal unitPrice, BigDecimal discountPercent, BigDecimal lineTotal) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discountPercent = discountPercent;
        this.lineTotal = lineTotal;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public OrderLineResponse toResponse() {
        return new OrderLineResponse(id, productId, quantity, unitPrice, discountPercent, lineTotal);
    }
}
