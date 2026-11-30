package ma.enset.ecommerce.customer.api;

import ma.enset.ecommerce.customer.command.CreateCustomerCommand;
import ma.enset.ecommerce.customer.command.UpdateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
public class CustomerCommandController {
    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<UUID> create(@RequestBody @jakarta.validation.Valid CustomerRequest request) {
        UUID customerId = UUID.randomUUID();
        commandGateway.sendAndWait(new CreateCustomerCommand(
                customerId, request.name(), request.address(), request.email(), request.phone()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(customerId)
                .toUri();
        return ResponseEntity.created(location).body(customerId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable("id") UUID id,
            @RequestBody @jakarta.validation.Valid CustomerRequest request) {
        commandGateway.sendAndWait(new UpdateCustomerCommand(
                id, request.name(), request.address(), request.email(), request.phone()));
        return ResponseEntity.noContent().build();
    }
}
