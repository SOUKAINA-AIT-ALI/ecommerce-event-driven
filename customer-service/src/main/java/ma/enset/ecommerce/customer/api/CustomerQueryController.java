package ma.enset.ecommerce.customer.api;

import ma.enset.ecommerce.customer.query.CustomerResponse;
import ma.enset.ecommerce.customer.query.CustomerListResponse;
import ma.enset.ecommerce.customer.query.FindAllCustomersQuery;
import ma.enset.ecommerce.customer.query.FindCustomerByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
public class CustomerQueryController {
    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable("id") UUID id) {
        Optional<CustomerResponse> customer = queryGateway.query(
                new FindCustomerByIdQuery(id), ResponseTypes.optionalInstanceOf(CustomerResponse.class)).join();
        return customer.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return queryGateway.query(
                new FindAllCustomersQuery(), ResponseTypes.instanceOf(CustomerListResponse.class))
                .join()
                .customers();
    }
}
