package ma.enset.ecommerce.customer.query;

import ma.enset.ecommerce.customer.event.CustomerCreatedEvent;
import ma.enset.ecommerce.customer.event.CustomerUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@Transactional
public class CustomerProjection {
    private final CustomerViewRepository repository;

    public CustomerProjection(CustomerViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        repository.save(new CustomerView(
                event.customerId(), event.name(), event.address(), event.email(), event.phone()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        repository.findById(event.customerId()).ifPresentOrElse(
                customer -> {
                    customer.update(event.name(), event.address(), event.email(), event.phone());
                    repository.save(customer);
                },
                () -> repository.save(new CustomerView(
                        event.customerId(), event.name(), event.address(), event.email(), event.phone())));
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public Optional<CustomerResponse> handle(FindCustomerByIdQuery query) {
        return repository.findById(query.customerId()).map(CustomerView::toResponse);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public CustomerListResponse handle(FindAllCustomersQuery query) {
        List<CustomerResponse> customers = repository.findAll().stream()
                .sorted(Comparator.comparing(CustomerView::getId))
                .map(CustomerView::toResponse)
                .toList();
        return new CustomerListResponse(customers);
    }
}
