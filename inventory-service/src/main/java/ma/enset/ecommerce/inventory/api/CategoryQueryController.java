package ma.enset.ecommerce.inventory.api;

import ma.enset.ecommerce.inventory.category.query.CategoryListResponse;
import ma.enset.ecommerce.inventory.category.query.CategoryResponse;
import ma.enset.ecommerce.inventory.category.query.FindAllCategoriesQuery;
import ma.enset.ecommerce.inventory.category.query.FindCategoryByIdQuery;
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
@RequestMapping("/api/categories")
public class CategoryQueryController {
    private final QueryGateway queryGateway;

    public CategoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/{id}")
    public CategoryResponse findById(@PathVariable("id") UUID id) {
        Optional<CategoryResponse> category = queryGateway.query(
                new FindCategoryByIdQuery(id), ResponseTypes.optionalInstanceOf(CategoryResponse.class)).join();
        return category.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    @GetMapping
    public List<CategoryResponse> findAll() {
        return queryGateway.query(new FindAllCategoriesQuery(), ResponseTypes.instanceOf(CategoryListResponse.class))
                .join().categories();
    }
}
