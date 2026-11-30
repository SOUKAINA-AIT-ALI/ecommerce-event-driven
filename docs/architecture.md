# Architecture technique

## Objectif et principes

L'application de commerce électronique est composée de microservices métier indépendants. Les commandes modifient l'état par des événements persistés (Event Sourcing) et les lectures utilisent des projections adaptées (CQRS). Axon Server assure le stockage et le routage des événements Axon. Kafka transporte les événements d'intégration vers les consommateurs asynchrones, notamment l'analytics en temps réel.

Les services métier sont `customer-service`, `inventory-service` et `order-service`. Chaque service sépare son modèle de commande de son modèle de lecture ; leurs bases MySQL sont dédiées et ne sont pas partagées. `common-api` contient les contrats échangés entre services, sans logique métier ni entités persistées communes.

## Vue des composants et des communications

```mermaid
flowchart LR
    Client[Frontend Angular ou React]
    KC[Keycloak\nOAuth2 / OIDC]
    GW[Gateway Service\nSpring Cloud Gateway]
    Eureka[Discovery Service\nEureka]
    Config[Config Service\nSpring Cloud Config]

    subgraph Business[Microservices métier]
        Customer[Customer Service\nCommand API + Aggregate Axon\nQuery API + projections]
        Inventory[Inventory Service\nCommand API + Aggregate Axon\nQuery API + projections]
        Order[Order Service\nCommand API + Aggregate Axon\nQuery API + projections]
    end

    Axon[Axon Server\nEvent Store + routage des commandes]
    DBc[(MySQL Customer\nprojections)]
    DBi[(MySQL Inventory\nprojections)]
    DBo[(MySQL Order\nprojections)]
    Kafka[(Kafka Broker)]
    Analytics[Analytics Service\nKafka Streams\nfenêtre de 5 secondes]
    Results[(Résultats analytiques)]

    Client -->|HTTPS / API REST, jeton OIDC| GW
    Client -. authentification .-> KC
    GW -. validation du jeton .-> KC
    GW -->|routage| Customer
    GW -->|routage| Inventory
    GW -->|routage| Order
    GW -. découverte .-> Eureka
    Customer -. inscription et configuration .-> Eureka
    Inventory -. inscription et configuration .-> Eureka
    Order -. inscription et configuration .-> Eureka
    GW -. configuration .-> Config
    Customer -. configuration .-> Config
    Inventory -. configuration .-> Config
    Order -. configuration .-> Config
    Analytics -. configuration .-> Config

    Customer <-->|commandes et événements Axon| Axon
    Inventory <-->|commandes et événements Axon| Axon
    Order <-->|commandes et événements Axon| Axon
    Customer -->|mise à jour des projections| DBc
    Inventory -->|mise à jour des projections| DBi
    Order -->|mise à jour des projections| DBo
    Order -->|événements d'intégration publiés| Kafka
    Kafka -->|flux de commandes| Analytics
    Analytics --> Results
```

## Responsabilités et flux

1. Le frontend s'authentifie auprès de Keycloak et adresse les appels REST au Gateway avec un jeton d'accès. Le Gateway vérifie le jeton OIDC et route les requêtes vers les services enregistrés dans Eureka.
2. Le Config Service fournit la configuration centralisée ; Eureka fournit la découverte des instances. Ces services techniques ne portent pas les règles métier.
3. Une requête d'écriture passe par l'API de commande du service concerné. L'aggregate Axon valide la commande, puis Axon Server conserve l'événement résultant dans le flux de l'aggregate. Les événements reconstruisent l'état métier.
4. Les handlers d'événements mettent à jour les projections MySQL propres au service. L'API de query lit ces projections et retourne les vues sans interroger le modèle de commande.
5. Pour l'analyse transversale, les événements de commande sont publiés dans Kafka. Analytics Service les consomme avec Kafka Streams et calcule le nombre de commandes et leur montant total sur des fenêtres temporelles de 5 secondes.

Les opérations entre microservices restent asynchrones par événements lorsque cela est pertinent. Un service ne lit pas directement la base d'un autre service. Les données client et produit référencées par une commande sont identifiées par leurs identifiants ; les détails nécessaires à l'historique de commande peuvent être copiés dans les lignes de commande au moment de la création.

## Déploiement logique

Les composants sont exécutés dans des conteneurs Docker. `docker-compose.infra.yml` démarre les dépendances d'infrastructure (Axon Server, Kafka et MySQL) pour le développement. Le Compose final ajoute les microservices et le frontend. Les paramètres de connexion et secrets sont injectés par configuration/environnement et ne sont pas codés en dur dans les images.

```mermaid
flowchart TB
    subgraph Docker[Environnement Docker Compose]
        AxonC[Axon Server]
        KafkaC[Kafka Broker]
        MysqlC[(MySQL)]
        ConfigC[Config Service]
        EurekaC[Discovery Service]
        GatewayC[Gateway Service]
        CustomerC[Customer Service]
        InventoryC[Inventory Service]
        OrderC[Order Service]
        AnalyticsC[Analytics Service]
        KeycloakC[Keycloak]
        FrontC[Frontend]
    end
    FrontC --> GatewayC
    GatewayC --> CustomerC
    GatewayC --> InventoryC
    GatewayC --> OrderC
    CustomerC --> AxonC
    InventoryC --> AxonC
    OrderC --> AxonC
    CustomerC --> MysqlC
    InventoryC --> MysqlC
    OrderC --> MysqlC
    OrderC --> KafkaC
    KafkaC --> AnalyticsC
    ConfigC -. configuration .-> GatewayC
    ConfigC -. configuration .-> CustomerC
    ConfigC -. configuration .-> InventoryC
    ConfigC -. configuration .-> OrderC
    ConfigC -. configuration .-> AnalyticsC
    GatewayC -. discovery .-> EurekaC
    CustomerC -. discovery .-> EurekaC
    InventoryC -. discovery .-> EurekaC
    OrderC -. discovery .-> EurekaC
    GatewayC -. authentication .-> KeycloakC
```

## Choix de persistance

Axon Server est l'Event Store des aggregates Axon et leur point de routage des commandes. MySQL sert aux projections de lecture CQRS (et aux données techniques qui ne relèvent pas du flux d'événements). Kafka est le journal de transport destiné aux consommateurs d'intégration et à Kafka Streams ; il ne remplace pas l'Event Store Axon dans cette architecture. Les événements publiés vers Kafka doivent avoir un contrat stable, défini dans `common-api`, et les consommateurs doivent tolérer les doublons et reprises de consommation.

## Périmètre des étapes

Cette architecture décrit la cible du projet. Les diagrammes de classes, l'infrastructure Docker, les services métier, l'analytics, le frontend, la sécurité et le Compose de livraison seront réalisés dans leurs étapes respectives.
