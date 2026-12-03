# air-quality-service — Microservice Qualité de l'air

Auteur : **Akrem Zaied** — équipe **4SSA15-G4** (projet Gestion Météo)

Ce dossier applique les 3 ateliers au microservice Qualité de l'air :
1. Implémentation Eureka server (Partie 1)
2. Observabilité avec Spring Boot Actuator (Partie 2)
3. Implémentation API Gateway

Le service utilise l'**Eureka** et la **Gateway communs de l'équipe** (`Backend/eureka` et `Backend/Gateway`).

| Composant           | Port | Nom dans Eureka     |
|---------------------|------|---------------------|
| eureka (équipe)     | 8761 | — (login `admin` / `admin123`) |
| Gateway (équipe)    | 8085 | GATEWAY             |
| air-quality-service | 8087 | AIR-QUALITY-SERVICE |
| MySQL (XAMPP)       | 3306 | —                   |

Versions : Spring Boot 4.1.2, Spring Cloud 2025.1.3, springdoc 3.1.1, Java 17.

## Ordre de démarrage
```
XAMPP : Start MySQL
cd Backend/eureka               && mvnw spring-boot:run
cd Backend/air-quality-service  && mvnw spring-boot:run
cd Backend/Gateway              && mvnw spring-boot:run
```
Infos pour la route de la Gateway : nom `air-quality-service`, port `8087`,
chemin `/api/air-quality/**`, Swagger `/api/air-quality/v3/api-docs`.


## CRUD (comme Job dans le TP : Spring Boot + JPA + MySQL)
Couches : `entity` → `repository` (JpaRepository) → `service` → `controller`. Base **MySQL** (XAMPP,
`jdbc:mysql://localhost:3306/airqualitydb`, utilisateur `root` sans mot de passe). La base est créée
automatiquement au premier démarrage ; quelques données sont insérées si les tables sont vides
(`DataInitializer`). **Démarrer MySQL dans XAMPP avant le service.**

| CRUD | Entité | URL |
|------|--------|-----|
| 1 | `AirQualityMeasurement` (ville, AQI, PM2.5, PM10, NO2, O3, niveau calculé) | `/api/air-quality/measurements` |
| 2 | `Pollutant` (code, nom, unité, seuil d'alerte) | `/api/air-quality/pollutants` |

`GET` (liste), `GET /{id}`, `POST` (201), `PUT /{id}`, `DELETE /{id}` (204) ; 404 si l'id n'existe pas,
400 si les champs obligatoires sont vides. En plus : `GET /measurements/city/{city}`.
Le chemin commence par `/api/air-quality/`, donc la route de la Gateway le couvre déjà :
`http://localhost:8085/api/air-quality/measurements`.

---

## TP 1 — Eureka
- Dépendance `spring-cloud-starter-netflix-eureka-client` dans `pom.xml`.
- `@EnableDiscoveryClient` sur `AirQualityServiceApplication`.
- `application.properties` : `spring.application.name=air-quality-service`, `eureka.client.service-url.defaultZone=http://admin:admin123@localhost:8761/eureka` (Eureka sécurisé).
- Endpoint hello : `GET http://localhost:8087/api/air-quality/hello` (renvoie aussi le port de l'instance).

**Plusieurs instances** (2e instance sur 8097) :
```
mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8097
```
Dans le dashboard http://localhost:8761 : `AIR-QUALITY-SERVICE` avec 2 instances (8087 et 8097).

## TP 2 — Actuator
- Dépendance `spring-boot-starter-actuator`.
- Endpoints exposés : `health, info, metrics, loggers` ; `show-details: always`.
- `eureka.client.healthcheck.enabled: true` : le statut de `/actuator/health` est envoyé à Eureka.
- `info.app.*` est publié dans `/actuator/info` (le lien de l'instance dans Eureka l'ouvre).
- **HealthIndicator personnalisé** : `health/AirQualityHealthIndicator` (composant `airQuality`).

| URL | Rôle |
|-----|------|
| http://localhost:8087/actuator/health | santé (UP / DOWN) |
| http://localhost:8087/actuator/info | infos du service |
| http://localhost:8087/actuator/metrics/jvm.memory.used | une métrique |
| http://localhost:8087/actuator/metrics/http.server.requests | nombre de requêtes HTTP (COUNT, MAX) |
| http://localhost:8087/actuator/loggers/com.meteo | niveau de log |

**Observer UP → DOWN dans Eureka :**
```
POST http://localhost:8087/api/air-quality/health-demo/down   -> /actuator/health = DOWN (HTTP 503)
POST http://localhost:8087/api/air-quality/health-demo/up     -> retour à UP
```
Après environ 30 s, l'instance passe DOWN dans le dashboard Eureka, puis repasse UP.

**Changer le niveau de log sans redémarrer :**
```
POST http://localhost:8087/actuator/loggers/com.meteo
Content-Type: application/json
{"configuredLevel": "DEBUG"}
```

## TP 3 — API Gateway
> Ce TP a d'abord été réalisé dans une Gateway personnelle (`Backend/api-gateway`, retirée depuis) :
> l'équipe utilise maintenant une seule Gateway commune, `Backend/Gateway` (port 8085).
> Les résultats et captures ci-dessous viennent de ces tests.
- Partie 1 : starters Gateway + Eureka Discovery Client, `@EnableDiscoveryClient`.
- Partie 2 (statique) : exemple `RouteLocator` vers `http://localhost:8087` (en commentaire dans `ApiGatewayApplication`).
- Partie 3 (dynamique) : route `Path=/api/air-quality/**` → `lb://air-quality-service` dans `application.yml`.
  > Depuis Spring Cloud 2025.0, le préfixe est `spring.cloud.gateway.server.webflux.routes`
  > et le starter est `spring-cloud-starter-gateway-server-webflux`.
- Logs `DEBUG` activés pour voir quelle instance est choisie.

**Question 2.b — algorithme par défaut :** **Round Robin** (`RoundRobinLoadBalancer`) :
les requêtes alternent 8087, 8097, 8087, 8097…

**Question 3 — autres algorithmes :** Round Robin, Random, Weighted, Zone preference,
Same instance preference, Health-check, Request-based sticky session.
**Random appliqué uniquement à air-quality-service** : `config/LoadBalancerConfig`
(`@LoadBalancerClient(name = "air-quality-service", ...)`) + `config/RandomLoadBalancerConfig`
(sans `@Configuration`, sinon Random s'appliquerait à tous les services).
Résultat observé sur 12 requêtes : 9 vers 8087 et 3 vers 8097 (pas d'alternance régulière).

**Partie 4 — Swagger / Postman :**
- Swagger du service : http://localhost:8087/swagger-ui.html
- Portail unifié via la Gateway de l'équipe : http://localhost:8085/swagger-ui.html
- Collection Postman : `postman/Atelier_API_Gateway_AirQuality.postman_collection.json`
  (Postman : Import → choisir le fichier).

**Bonus — Circuit Breaker** (testé dans la Gateway personnelle) : filtre `CircuitBreaker` (`airQualityCB`)
sur la route. En arrêtant air-quality-service, la Gateway répondait 503 avec
`"Service Qualite de l'air temporairement indisponible"`.

## Captures (tests réalisés)

**TP Eureka — 2 instances AIR-QUALITY-SERVICE (8087 et 8097) + API-GATEWAY**
![Eureka 2 instances](captures/01-eureka-2-instances.png)

**TP Actuator — /actuator/health (UP) avec le HealthIndicator `airQuality`**
![Health UP](captures/02-actuator-health-up.png)

**TP Actuator — /actuator/info**
![Info](captures/03-actuator-info.png)

**TP Actuator — panne simulée : /actuator/health passe DOWN (HTTP 503)**
![Health DOWN](captures/05-actuator-health-down.png)

**TP Actuator — l'instance 8087 passe DOWN dans Eureka, 8097 reste UP**
![Eureka DOWN](captures/06-eureka-instance-down.png)
> Le bandeau rouge « EMERGENCY » est le mode d'auto-protection d'Eureka : normal en local avec peu d'instances.

Quand 8087 est DOWN, la Gateway n'envoie plus les requêtes qu'à 8097
(voir [07-gateway-evite-instance-down.txt](captures/07-gateway-evite-instance-down.txt)) :
une instance malade n'est plus proposée aux autres services.

**TP Gateway — load balancing Random (20 requêtes)** : ordre irrégulier, 11 vers 8087 et 9 vers 8097
(voir [04-load-balancing-random.txt](captures/04-load-balancing-random.txt)).

**TP Gateway — portail Swagger unifié via la Gateway**
![Swagger Gateway](captures/08-swagger-unifie-gateway.png)
