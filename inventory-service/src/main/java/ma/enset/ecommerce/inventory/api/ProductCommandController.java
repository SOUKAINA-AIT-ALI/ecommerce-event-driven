package ma.enset.ecommerce.inventory.api;

import jakarta.validation.Valid;
import ma.enset.ecommerce.inventory.product.command.CreateProductCommand;
import ma.enset.ecommerce.inventory.product.command.UpdateProductCommand;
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
@RequestMapping("/api/products")
public class ProductCommandController {
    private final CommandGateway commandGateway;

    public ProductCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<UUID> create(@RequestBody @Valid ProductRequest request) {
        UUID productId = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateProductCommand(productId, request.categoryId(), request.name(),
                request.price(), request.stockQuantity(), request.status()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(productId).toUri();
        return ResponseEntity.created(location).body(productId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable("id") UUID id, @RequestBody @Valid ProductRequest request) {
        commandGateway.sendAndWait(new UpdateProductCommand(id, request.name(), request.price(),
                request.stockQuantity(), request.status()));
        return ResponseEntity.noContent().build();
    }
}
