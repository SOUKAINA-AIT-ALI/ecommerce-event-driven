package ma.enset.ecommerce.inventory.category.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateCategoryCommand(
        @TargetAggregateIdentifier UUID categoryId,
        String name,
        String description
) {
}
