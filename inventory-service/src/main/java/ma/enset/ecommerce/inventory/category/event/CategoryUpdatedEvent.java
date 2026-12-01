package ma.enset.ecommerce.inventory.category.event;

import java.util.UUID;

public record CategoryUpdatedEvent(UUID categoryId, String name, String description) {
}
