package ma.enset.ecommerce.inventory.category.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "category_view")
public class CategoryView {
    @Id
    private UUID id;
    private String name;
    private String description;

    protected CategoryView() {
    }

    public CategoryView(UUID id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public void update(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public CategoryResponse toResponse() {
        return new CategoryResponse(id, name, description);
    }
}
