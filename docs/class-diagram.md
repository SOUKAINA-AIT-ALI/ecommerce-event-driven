# Diagramme de classes global

Le diagramme présente le modèle métier de l'énoncé et sa séparation CQRS. Chaque bloc est un diagramme de classes Mermaid standard. Les commandes ciblent les aggregates, qui émettent les événements ; les événements alimentent les projections de lecture. Les services se référencent par identifiant et ne partagent pas leurs bases.

## Customer Service

```mermaid
classDiagram
    direction LR

    class CustomerAggregate {
        <<Aggregate>>
        +UUID id
        +String name
        +String address
        +String email
        +String phone
        +create(command)
        +changeDetails(command)
    }

    class CreateCustomerCommand {
        <<Command>>
        +UUID customerId
        +String name
        +String address
        +String email
        +String phone
    }

    class ChangeCustomerDetailsCommand {
        <<Command>>
    }

    class CustomerCreatedEvent {
        <<Event>>
    }

    class CustomerDetailsChangedEvent {
        <<Event>>
    }

    CreateCustomerCommand ..> CustomerAggregate : cible
    ChangeCustomerDetailsCommand ..> CustomerAggregate : cible
    CustomerAggregate ..> CustomerCreatedEvent : émet
    CustomerAggregate ..> CustomerDetailsChangedEvent : émet
```

## Inventory Service

```mermaid
classDiagram
    direction LR

    class CategoryAggregate {
        <<Aggregate>>
        +UUID id
        +String name
        +String description
    }

    class ProductAggregate {
        <<Aggregate>>
        +UUID id
        +UUID categoryId
        +String name
        +BigDecimal price
        +int stockQuantity
        +ProductStatus status
    }

    class ProductStatus {
        <<enumeration>>
        AVAILABLE
        OUT_OF_STOCK
        IN_PRODUCTION
        DISCONTINUED
    }

    class CreateCategoryCommand {
        <<Command>>
    }

    class CreateProductCommand {
        <<Command>>
    }

    class UpdateProductStockCommand {
        <<Command>>
    }

    class CategoryCreatedEvent {
        <<Event>>
    }

    class ProductCreatedEvent {
        <<Event>>
    }

    class ProductStockUpdatedEvent {
        <<Event>>
    }

    CategoryAggregate "1" <-- "0..*" ProductAggregate : categoryId
    ProductAggregate --> ProductStatus : statut
    CreateCategoryCommand ..> CategoryAggregate : cible
    CreateProductCommand ..> ProductAggregate : cible
    UpdateProductStockCommand ..> ProductAggregate : cible
    CategoryAggregate ..> CategoryCreatedEvent : émet
    ProductAggregate ..> ProductCreatedEvent : émet
    ProductAggregate ..> ProductStockUpdatedEvent : émet
```

## Order Service

```mermaid
classDiagram
    direction LR

    class OrderAggregate {
        <<Aggregate>>
        +UUID id
        +UUID customerId
        +LocalDateTime orderDate
        +LocalDateTime deliveryDate
        +String deliveryAddress
        +OrderStatus status
        +List~OrderLine~ lines
        +create(command)
        +addLine(command)
        +changeStatus(command)
    }

    class OrderLine {
        +UUID id
        +UUID productId
        +int quantity
        +BigDecimal unitPrice
        +BigDecimal discountPercent
    }

    class OrderStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        ABANDONED
        PREPARING
        SHIPPED
        DELIVERED
    }

    class CreateOrderCommand {
        <<Command>>
    }

    class AddOrderLineCommand {
        <<Command>>
    }

    class ChangeOrderStatusCommand {
        <<Command>>
    }

    class OrderCreatedEvent {
        <<Event>>
    }

    class OrderLineAddedEvent {
        <<Event>>
    }

    class OrderStatusChangedEvent {
        <<Event>>
    }

    OrderAggregate "1" *-- "2..*" OrderLine : lignes
    OrderAggregate --> OrderStatus : statut
    OrderAggregate ..> CreateOrderCommand : traite
    OrderAggregate ..> AddOrderLineCommand : traite
    OrderAggregate ..> ChangeOrderStatusCommand : traite
    OrderAggregate ..> OrderCreatedEvent : émet
    OrderAggregate ..> OrderLineAddedEvent : émet
    OrderAggregate ..> OrderStatusChangedEvent : émet
```

## Projections et analytics Kafka

```mermaid
classDiagram
    direction LR

    class CustomerCreatedEvent {
        <<Event>>
    }

    class CustomerDetailsChangedEvent {
        <<Event>>
    }

    class CategoryCreatedEvent {
        <<Event>>
    }

    class ProductCreatedEvent {
        <<Event>>
    }

    class ProductStockUpdatedEvent {
        <<Event>>
    }

    class OrderCreatedEvent {
        <<Event>>
    }

    class OrderLineAddedEvent {
        <<Event>>
    }

    class OrderStatusChangedEvent {
        <<Event>>
    }

    class CustomerView {
        <<View>>
        +UUID id
        +String name
        +String address
        +String email
        +String phone
    }

    class CategoryView {
        <<View>>
        +UUID id
        +String name
        +String description
    }

    class ProductView {
        <<View>>
        +UUID id
        +UUID categoryId
        +String categoryName
        +String name
        +BigDecimal price
        +int stockQuantity
        +ProductStatus status
    }

    class OrderView {
        <<View>>
        +UUID id
        +UUID customerId
        +LocalDateTime orderDate
        +LocalDateTime deliveryDate
        +String deliveryAddress
        +OrderStatus status
        +BigDecimal total
    }

    class OrderLineView {
        <<View>>
        +UUID id
        +UUID productId
        +int quantity
        +BigDecimal unitPrice
        +BigDecimal discountPercent
        +BigDecimal lineTotal
    }

    class FindCustomerQuery

    class FindProductsQuery

    class FindOrderQuery

    class OrderPlacedIntegrationEvent {
        <<Event>>
        +UUID orderId
        +UUID customerId
        +BigDecimal total
        +Instant occurredAt
    }

    class Kafka

    class AnalyticsService

    CustomerCreatedEvent ..> CustomerView : projette
    CustomerDetailsChangedEvent ..> CustomerView : met à jour
    CategoryCreatedEvent ..> CategoryView : projette
    ProductCreatedEvent ..> ProductView : projette
    ProductStockUpdatedEvent ..> ProductView : met à jour
    OrderCreatedEvent ..> OrderView : projette
    OrderLineAddedEvent ..> OrderLineView : projette
    OrderStatusChangedEvent ..> OrderView : met à jour
    FindCustomerQuery ..> CustomerView : lit
    FindProductsQuery ..> ProductView : lit
    FindOrderQuery ..> OrderView : lit
    OrderView "1" *-- "0..*" OrderLineView : lignes projetées
    OrderStatusChangedEvent ..> OrderPlacedIntegrationEvent : publie si commande confirmée
    OrderPlacedIntegrationEvent ..> Kafka : publication
    Kafka ..> AnalyticsService : consommation Kafka Streams
```

## Stockage des événements

```mermaid
classDiagram
    direction LR

    class CustomerAggregate {
        <<Aggregate>>
    }

    class CategoryAggregate {
        <<Aggregate>>
    }

    class ProductAggregate {
        <<Aggregate>>
    }

    class OrderAggregate {
        <<Aggregate>>
    }

    class AxonServer

    CustomerAggregate ..> AxonServer : événements Axon
    CategoryAggregate ..> AxonServer : événements Axon
    ProductAggregate ..> AxonServer : événements Axon
    OrderAggregate ..> AxonServer : événements Axon
```

## Notes de modélisation

- Les noms d'attributs sont en anglais pour rester cohérents avec les identifiants Java ; les états reprennent ceux de l'énoncé : disponible, rupture, production, abandon et créé, activé, abandonné, en préparation, expédié, livré.
- `customerId` et `productId` sont des références par identifiant vers les autres services. `OrderLine` conserve le prix unitaire et la remise appliquée à la commande afin que son historique ne change pas avec le catalogue. Dans l'implémentation, la remise est un pourcentage entre 0 et 100.
- `OrderPlacedIntegrationEvent` est le contrat Kafka consommé par l'analytics. L'événement métier Axon et le contrat Kafka sont distincts et n'ont pas à partager la même classe ou le même schéma.
- Les classes `*View` sont des modèles de lecture CQRS, projetés à partir des événements et persistés dans la base de lecture de leur service. Axon Server stocke les événements des aggregates ; Kafka transporte les événements d'intégration.
- Axon Server stocke les événements des aggregates et route les commandes Axon. Kafka transporte les événements d'intégration ; Analytics Service calcule le nombre et le montant total des commandes dans des fenêtres de 5 secondes.
