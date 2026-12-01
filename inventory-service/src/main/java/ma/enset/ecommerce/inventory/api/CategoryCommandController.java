package ma.enset.ecommerce.inventory.api;

import jakarta.validation.Valid;
import ma.enset.ecommerce.inventory.category.command.CreateCategoryCommand;
import ma.enset.ecommerce.inventory.category.command.UpdateCategoryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class CategoryCommandController {
    private final CommandGateway commandGateway;

    public CategoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<UUID> create(@RequestBody @Valid CategoryRequest request) {
        UUID categoryId = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateCategoryCommand(categoryId, request.name(), request.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(categoryId).toUri();
        return ResponseEntity.created(location).body(categoryId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable("id") UUID id, @RequestBody @Valid CategoryRequest request) {
        commandGateway.sendAndWait(new UpdateCategoryCommand(id, request.name(), request.description()));
        return ResponseEntity.noContent().build();
    }
}
