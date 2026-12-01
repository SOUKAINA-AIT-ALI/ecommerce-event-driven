package ma.enset.ecommerce.inventory.category.query;

import java.util.UUID;

public record CategoryResponse(UUID id, String name, String description) {
}
