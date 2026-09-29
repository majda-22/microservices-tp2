# TP2 — Architecture microservices de facturation

**Réalisé par : Majda Ait Lamouden**  
**Filière : II-BDCC 3**  
**Module : Systèmes Distribués et DevOps**

## Problématique

L'application gère des clients, un catalogue de produits et des factures. Chaque service métier conserve ses propres données. La facture rassemble les informations distantes avec OpenFeign, tandis que Spring Cloud fournit l'annuaire, la configuration centralisée et le point d'entrée HTTP.

## Architecture

```mermaid
flowchart TD
 Angular[Client Angular :4200] --> Gateway[Gateway :8888]
 Gateway --> Customers[customer-service :8281]
 Gateway --> Products[inventory-service :8282]
 Gateway --> Bills[billing-service :8283]
 Bills -->|OpenFeign| Customers
 Bills -->|OpenFeign| Products
 Customers --> CDB[(H2 clients)]
 Products --> PDB[(H2 produits)]
 Bills --> BDB[(H2 factures)]
 Gateway -. découverte .-> Eureka[Eureka :8761]
 Customers -. enregistrement .-> Eureka
 Products -. enregistrement .-> Eureka
 Bills -. enregistrement .-> Eureka
 Config[Config Server :8889] --> Git[config-repo dans Git]
 Config -. propriétés .-> Customers
 Config -. propriétés .-> Products
 Config -. propriétés .-> Bills
```

Le projet utilise Java 17, Spring Boot 3.3.5 et Spring Cloud 2023.0.3. Le client Angular 20 est construit avec esbuild ; le compilateur Angular est chargé pour l'exécution des composants. Node.js 20.19 ou une version compatible plus récente est nécessaire.

## Exécution reproductible

```bash
mvn clean verify
cd frontend
npm ci
npm run build
cd ..
./start.sh
# Après consultation et tests :
./stop.sh
```

Les scripts doivent être lancés depuis un clone Git du dépôt : le serveur de configuration lit les fichiers versionnés du dépôt local. Il est possible de sélectionner une autre source avec `CONFIG_GIT_URI`. Les PID et journaux temporaires sont placés dans `.runtime/`, qui est exclu du versionnement. L'ordre de démarrage respecte les dépendances entre Eureka, Config Server, services métier et Gateway.

## Services métier et persistance

`customer-service` propose les opérations CRUD sur les clients, avec validation du nom et de l'adresse électronique. `inventory-service` gère les produits, leur prix décimal et leur quantité disponible. Les endpoints `/customers` et `/products` possèdent chacun leur documentation Swagger à `/swagger-ui/index.html` sur le port du service.

`billing-service` persiste la date de facture, l'identifiant du client et les lignes de produits. Une ligne mémorise la quantité et le prix unitaire lors de la facturation. Le total utilise ces prix mémorisés ; une modification ultérieure du catalogue ne modifie donc pas une facture existante.

L'endpoint `/api/bills/1` enrichit la facture en appelant les deux autres services par leur nom logique. Les détails distants sont des modèles de transport, sans association JPA entre bases de données différentes.

## Annuaire Eureka et routage

Chaque service s'enregistre dans Eureka. La capture montre les applications réellement enregistrées pendant la vérification.

![Services enregistrés dans Eureka](screenshots/01-eureka.png)

La Gateway active par défaut le routage dynamique. Par exemple, `/customer-service/customers` est envoyé au service découvert sous le nom `customer-service`. Le préfixe du service est retiré avant transmission.

Un profil `static` désactive ce mécanisme et déclare trois routes vers les adresses locales fixes. Pour le tester indépendamment de la Gateway principale :

```bash
java -jar gateway-service/target/gateway-service-1.0.0.jar \
  --spring.profiles.active=static --server.port=8890
```

![Lecture via la Gateway avec configuration statique](screenshots/07-static-routing.png)

Une fois les deux instances de Gateway démarrées, `python3 verification/check.py` exécute les contrôles HTTP. Le scénario `python3 verification/failure-check.py` arrête le service client de ce TP pour vérifier la réponse dégradée ; il doit être suivi de `./stop.sh` puis de `./start.sh` pour rétablir une session complète.

Les deux stratégies conduisent aux mêmes ressources. Le routage dynamique suit les instances enregistrées, alors que les routes statiques nécessitent une mise à jour en cas de déplacement des services.

## Configuration centralisée dans Git

Le répertoire `config-repo` contient un fichier partagé et les paramètres propres aux bases H2 des services. Le serveur utilise son backend Git avec un clone local dédié dans `.runtime/config-source` ; l'endpoint `/customer-service/default` expose notamment les propriétés et la révision Git utilisées.

![Configuration du service client obtenue depuis Git](screenshots/02-config.png)

Le contrôleur `/config-info` du service client porte `@RefreshScope`. Après modification et commit d'une propriété, `POST /actuator/refresh` permet sa relecture. Le test a effectivement modifié la propriété versionnée puis vérifié sa nouvelle valeur sans redémarrer le service ; le résultat est conservé dans `verification/config-refresh.json`. Ce POST nécessite le type de contenu `application/json`. Les endpoints Actuator exposés servent au TP local et devraient être protégés lors d'un déploiement.

## OpenFeign et résilience

Les interfaces `CustomerClient` et `ProductClient` déclarent les appels HTTP distants. Spring Cloud LoadBalancer résout les instances avec Eureka. Les délais de connexion et de lecture sont limités ; Resilience4j fournit les circuits de protection.

Une indisponibilité distante retourne une facture portant `degraded: true` et des libellés explicites. Les identifiants et les prix de facturation sont conservés. Le résultat ne présente donc pas des informations de repli comme des données effectivement obtenues du catalogue.

![Facture enrichie exécutée depuis Swagger UI](screenshots/03-billing-swagger.png)

La vérification inclut l'arrêt temporaire du service client : le service de facturation continue à répondre, signale la dégradation et conserve le total. Les résultats HTTP et les assertions sont conservés dans `verification/results.json`.

![Réponse partielle lors de l'indisponibilité du service client](screenshots/08-fallback.png)

## Client Angular

Le client appelle la Gateway pour afficher successivement les clients, les produits et la facture enrichie. Les erreurs réseau et les réponses dégradées apparaissent dans l'interface. La configuration CORS autorise l'origine locale `http://localhost:4200`.

![Liste des clients dans Angular](screenshots/04-angular-customers.png)

![Catalogue des produits dans Angular](screenshots/05-angular-products.png)

![Détail de la facture dans Angular](screenshots/06-angular-bill.png)

## Résultats et limites

La validation couvre la disponibilité des six services, leur enregistrement dans Eureka, les propriétés servies depuis Git, les lectures par routage dynamique et statique, la composition OpenFeign, le total de la facture et le comportement de repli après une panne injectée. Les trois vues Angular ont été ouvertes dans Chrome.

Les bases H2 sont temporaires et le jeu de données est réinitialisé au démarrage. La facturation ne réalise pas une transaction distribuée de réservation du stock. La gestion de l'authentification, la propagation des traces et le déploiement sur plusieurs machines constitueraient les prolongements de cette architecture.
