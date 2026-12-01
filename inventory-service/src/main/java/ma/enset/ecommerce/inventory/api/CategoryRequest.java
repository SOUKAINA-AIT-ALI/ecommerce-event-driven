package ma.enset.ecommerce.inventory.api;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(@NotBlank String name, @NotBlank String description) {
}
