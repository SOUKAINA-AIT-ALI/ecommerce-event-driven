package ma.enset.ecommerce.inventory.query;

import ma.enset.ecommerce.inventory.category.event.CategoryCreatedEvent;
import ma.enset.ecommerce.inventory.category.event.CategoryUpdatedEvent;
import ma.enset.ecommerce.inventory.category.query.CategoryListResponse;
import ma.enset.ecommerce.inventory.category.query.CategoryResponse;
import ma.enset.ecommerce.inventory.category.query.CategoryView;
import ma.enset.ecommerce.inventory.category.query.CategoryViewRepository;
import ma.enset.ecommerce.inventory.category.query.FindAllCategoriesQuery;
import ma.enset.ecommerce.inventory.category.query.FindCategoryByIdQuery;
import ma.enset.ecommerce.inventory.product.event.ProductCreatedEvent;
import ma.enset.ecommerce.inventory.product.event.ProductUpdatedEvent;
import ma.enset.ecommerce.inventory.product.query.FindProductByIdQuery;
import ma.enset.ecommerce.inventory.product.query.FindProductsQuery;
import ma.enset.ecommerce.inventory.product.query.ProductListResponse;
import ma.enset.ecommerce.inventory.product.query.ProductResponse;
import ma.enset.ecommerce.inventory.product.query.ProductView;
import ma.enset.ecommerce.inventory.product.query.ProductViewRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@Transactional
public class InventoryProjection {
    private final CategoryViewRepository categoryRepository;
    private final ProductViewRepository productRepository;

    public InventoryProjection(CategoryViewRepository categoryRepository, ProductViewRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(new CategoryView(event.categoryId(), event.name(), event.description()));
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {
        categoryRepository.findById(event.categoryId()).ifPresentOrElse(
                category -> {
                    category.update(event.name(), event.description());
                    categoryRepository.save(category);
                },
                () -> categoryRepository.save(
                        new CategoryView(event.categoryId(), event.name(), event.description())));
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        productRepository.save(new ProductView(event.productId(), event.categoryId(), event.name(),
                event.price(), event.stockQuantity(), event.status()));
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        productRepository.findById(event.productId()).ifPresentOrElse(
                product -> {
                    product.update(event.name(), event.price(), event.stockQuantity(), event.status());
                    productRepository.save(product);
                },
                () -> productRepository.save(new ProductView(event.productId(), null, event.name(),
                        event.price(), event.stockQuantity(), event.status())));
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public Optional<CategoryResponse> handle(FindCategoryByIdQuery query) {
        return categoryRepository.findById(query.categoryId()).map(CategoryView::toResponse);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public CategoryListResponse handle(FindAllCategoriesQuery query) {
        List<CategoryResponse> categories = categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(CategoryView::getId))
                .map(CategoryView::toResponse)
                .toList();
        return new CategoryListResponse(categories);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public Optional<ProductResponse> handle(FindProductByIdQuery query) {
        return productRepository.findById(query.productId()).map(this::toResponse);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public ProductListResponse handle(FindProductsQuery query) {
        List<ProductView> products = query.categoryId() == null
                ? productRepository.findAll()
                : productRepository.findByCategoryId(query.categoryId());
        List<ProductResponse> responses = products.stream()
                .sorted(Comparator.comparing(ProductView::getId))
                .map(this::toResponse)
                .toList();
        return new ProductListResponse(responses);
    }

    private ProductResponse toResponse(ProductView product) {
        String categoryName = product.getCategoryId() == null
                ? null
                : categoryRepository.findById(product.getCategoryId()).map(CategoryView::getName).orElse(null);
        return new ProductResponse(product.getId(), product.getCategoryId(), categoryName, product.getName(),
                product.getPrice(), product.getStockQuantity(), product.getStatus());
    }
}
