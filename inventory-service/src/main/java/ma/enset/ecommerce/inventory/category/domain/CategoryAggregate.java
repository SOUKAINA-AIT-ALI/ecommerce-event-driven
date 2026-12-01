package ma.enset.ecommerce.inventory.category.domain;

import ma.enset.ecommerce.inventory.category.command.CreateCategoryCommand;
import ma.enset.ecommerce.inventory.category.command.UpdateCategoryCommand;
import ma.enset.ecommerce.inventory.category.event.CategoryCreatedEvent;
import ma.enset.ecommerce.inventory.category.event.CategoryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

@Aggregate
public class CategoryAggregate {
    @AggregateIdentifier
    private UUID categoryId;
    private String name;
    private String description;

    protected CategoryAggregate() {
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        requireDetails(command.categoryId(), command.name(), command.description());
        AggregateLifecycle.apply(new CategoryCreatedEvent(
                command.categoryId(), command.name().trim(), command.description().trim()));
    }

    @CommandHandler
    public void handle(UpdateCategoryCommand command) {
        requireDetails(command.categoryId(), command.name(), command.description());
        AggregateLifecycle.apply(new CategoryUpdatedEvent(
                categoryId, command.name().trim(), command.description().trim()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        categoryId = event.categoryId();
        apply(event.name(), event.description());
    }

    @EventSourcingHandler
    public void on(CategoryUpdatedEvent event) {
        apply(event.name(), event.description());
    }

    private void apply(String name, String description) {
        this.name = name;
        this.description = description;
    }

    private static void requireDetails(UUID id, String name, String description) {
        if (id == null || name == null || name.isBlank() || description == null || description.isBlank()) {
            throw new IllegalArgumentException("Category id, name and description are required");
        }
    }
}
