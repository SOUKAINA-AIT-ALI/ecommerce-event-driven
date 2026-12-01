package ma.enset.ecommerce.inventory.api;

import ma.enset.ecommerce.inventory.product.query.FindProductByIdQuery;
import ma.enset.ecommerce.inventory.product.query.FindProductsQuery;
import ma.enset.ecommerce.inventory.product.query.ProductListResponse;
import ma.enset.ecommerce.inventory.product.query.ProductResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductQueryController {
    private final QueryGateway queryGateway;

    public ProductQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable("id") UUID id) {
        Optional<ProductResponse> product = queryGateway.query(
                new FindProductByIdQuery(id), ResponseTypes.optionalInstanceOf(ProductResponse.class)).join();
        return product.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @GetMapping
    public List<ProductResponse> findAll(@RequestParam(name = "categoryId", required = false) UUID categoryId) {
        return queryGateway.query(new FindProductsQuery(categoryId), ResponseTypes.instanceOf(ProductListResponse.class))
                .join().products();
    }
}
