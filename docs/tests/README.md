| N° | Scénario | Résultat attendu | Nom de l'image | Résultat obtenu |
|---:|---|---|---|---|
| 01 | Swagger — `POST /api/customers` avec `{"name":"Amina El Idrissi","address":"Casablanca","email":"amina@example.ma","phone":"+212600000001"}` | HTTP `201`, UUID du client dans le corps et en-tête `Location` | `01-create-customer.png` | |
| 02 | Swagger — `GET /api/customers/{id}` avec l'UUID retourné au test 01 | HTTP `200`, objet client avec ses quatre champs | `02-read-customer.png` | |
| 03 | Swagger — `PUT /api/customers/{id}` avec `{"name":"Amina El Idrissi","address":"Rabat","email":"amina@example.ma","phone":"+212600000001"}` | HTTP `204` | `03-update-customer.png` | |
| 04 | Swagger — `GET /api/customers` | HTTP `200`, liste contenant le client modifié | `04-list-customers.png` | |
| 05 | Swagger — `GET /api/customers/00000000-0000-0000-0000-000000000000` | HTTP `404`, client absent | `05-customer-not-found.png` | |
| 06 | Swagger — `POST /api/customers` avec `{"name":"","address":"Casablanca","email":"invalide","phone":"+212600000001"}` | HTTP `400`, requête rejetée par validation | `06-invalid-customer.png` | |
| 07 | Axon Server — `http://localhost:8024`, contexte `default`, Event Store / Search, inspecter `CustomerCreatedEvent` et `CustomerUpdatedEvent` du client | Les deux événements sont visibles avec le même `customerId` ; le second porte l'adresse `Rabat` | `07-axon-customer-events.png` | |
| 08 | IntelliJ Database — `customer_db`, exécuter `SELECT * FROM customer_view;` | Ligne du client présente avec l'adresse `Rabat` | `08-mysql-customer-view.png` | |
| 09 | IntelliJ Terminal — `mvn -pl customer-service -am test` (fixtures Axon : création, modification, nom invalide) | `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` | `09-junit-axon-fixtures.png` | |
