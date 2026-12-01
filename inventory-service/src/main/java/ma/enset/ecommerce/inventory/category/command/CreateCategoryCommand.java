package ma.enset.ecommerce.inventory.category.command;

import java.util.UUID;

public record CreateCategoryCommand(UUID categoryId, String name, String description) {
}
