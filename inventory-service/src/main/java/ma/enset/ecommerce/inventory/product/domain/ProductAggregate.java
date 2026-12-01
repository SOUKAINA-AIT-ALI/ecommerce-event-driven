package ma.enset.ecommerce.inventory.product.domain;

import ma.enset.ecommerce.inventory.product.command.CreateProductCommand;
import ma.enset.ecommerce.inventory.product.command.UpdateProductCommand;
import ma.enset.ecommerce.inventory.product.event.ProductCreatedEvent;
import ma.enset.ecommerce.inventory.product.event.ProductUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.UUID;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private UUID productId;
    private UUID categoryId;
    private String name;
    private BigDecimal price;
    private int stockQuantity;
    private ProductStatus status;

    protected ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        validate(command.productId(), command.categoryId(), command.name(),
                command.price(), command.stockQuantity(), command.status());
        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.productId(), command.categoryId(), command.name().trim(), command.price(),
                command.stockQuantity(), command.status()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand command) {
        validate(command.productId(), categoryId, command.name(),
                command.price(), command.stockQuantity(), command.status());
        AggregateLifecycle.apply(new ProductUpdatedEvent(
                productId, command.name().trim(), command.price(), command.stockQuantity(), command.status()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        productId = event.productId();
        categoryId = event.categoryId();
        apply(event.name(), event.price(), event.stockQuantity(), event.status());
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        apply(event.name(), event.price(), event.stockQuantity(), event.status());
    }

    private void apply(String name, BigDecimal price, int stockQuantity, ProductStatus status) {
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = status;
    }

    private static void validate(UUID productId, UUID categoryId, String name,
                                 BigDecimal price, int stockQuantity, ProductStatus status) {
        if (productId == null || categoryId == null || name == null || name.isBlank()
                || price == null || price.signum() < 0 || stockQuantity < 0 || status == null) {
            throw new IllegalArgumentException("Product id, category, name, non-negative price/stock and status are required");
        }
    }
}
