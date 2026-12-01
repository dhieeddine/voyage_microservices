# Microservice Hôtels

Microservice métier interne pour la recherche d'hôtels et la réservation de chambres. Il est destiné à être appelé par l'orchestrateur de voyages et ne doit pas être exposé directement au frontend. Les périodes de réservation sont gérées en dates locales et suivent l'intervalle semi-ouvert `[dateArrivee, dateDepart)` : deux séjours qui se suivent le même jour ne se chevauchent pas.

## Stack technique

- Java 17, Spring Boot 3.4.4, Maven
- Spring Web, Spring Data JPA / Hibernate
- H2 en mémoire en profil `dev`; PostgreSQL en profil `prod`
- Spring Security OAuth2 Resource Server et JWT Keycloak en production
- Springdoc OpenAPI / Swagger UI

## Lancement local

Depuis le dossier `hotels` :

```powershell
mvn spring-boot:run
```

Le service démarre sur `http://localhost:8082`. Le profil par défaut `dev` crée les tables H2 au démarrage, insère trois hôtels et cinq chambres par hôtel, et ne requiert pas de JWT. Ce profil est uniquement destiné au développement local.

- Swagger UI : `http://localhost:8082/swagger-ui.html`
- OpenAPI : `http://localhost:8082/v3/api-docs`
- Console H2 : `http://localhost:8082/h2-console`

## Configuration de production

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Variables d'environnement requises :

| Variable | Description |
|---|---|
| `DATABASE_URL` | URL JDBC PostgreSQL, par exemple `jdbc:postgresql://localhost:5432/hotels` |
| `DATABASE_USERNAME` | Utilisateur PostgreSQL |
| `DATABASE_PASSWORD` | Mot de passe PostgreSQL |
| `KEYCLOAK_ISSUER_URI` | Issuer URI du realm Keycloak |

Le jeton JWT doit avoir une signature et un issuer valides, et contenir l'audience `service-hotels`. Les opérations d'administration requièrent le rôle `ADMIN` dans `realm_access.roles`. Hibernate utilise `ddl-auto: validate` en production : le schéma doit être créé avant le lancement.

## Endpoints REST

Toutes les routes sont préfixées par `/api/v1`.

| Méthode | URI | Description |
|---|---|---|
| `GET` | `/hotels?ville=&dateArrivee=&dateDepart=` | Recherche des hôtels; filtres facultatifs. Les deux dates doivent être fournies ensemble pour filtrer par disponibilité |
| `GET` | `/hotels/{hotelId}` | Détail d'un hôtel |
| `GET` | `/hotels/{hotelId}/chambres?dateArrivee=&dateDepart=` | Chambres actives; les dates facultatives filtrent les réservations qui chevauchent |
| `POST` | `/hotels/{hotelId}/reservations` | Réserve une chambre pour une période |
| `GET` | `/reservations-hotel/{id}` | Consulte une réservation |
| `DELETE` | `/reservations-hotel/{id}` | Compensation : annule la réservation et libère la période (`204`) |
| `POST` | `/hotels` | Administration : crée un hôtel (rôle `ADMIN` en production) |
| `POST` | `/hotels/{id}/chambres` | Administration : ajoute une chambre (rôle `ADMIN` en production) |

Exemple de réservation :

```http
POST /api/v1/hotels/1/reservations
Content-Type: application/json
X-Correlation-ID: voyage-123

{
  "chambreId": 1,
  "userId": "user-123",
  "dateArrivee": "2030-06-10",
  "dateDepart": "2030-06-12"
}
```

## Disponibilité et concurrence

Une chambre est réservée si son indicateur `disponible` est actif et qu'aucune réservation `CONFIRMEE` ne chevauche la période demandée. La date de départ est exclue de l'intervalle : le départ d'un client et l'arrivée d'un autre peuvent être le même jour.

La ligne de la chambre est verrouillée par un verrou pessimiste pendant le test de chevauchement et l'insertion. Les demandes concurrentes portant sur la même chambre sont ainsi sérialisées. Une chambre non disponible ou une période déjà réservée retourne `409 Conflict` avec le code `CHAMBRE_INDISPONIBLE`.

La compensation est une annulation logique : le statut passe à `ANNULEE`. La disponibilité des périodes est calculée à partir des seules réservations confirmées; l'annulation rend donc la période réservable à nouveau et ne supprime pas l'historique.

## Erreurs et correlation ID

Les erreurs applicatives suivent le format :

```json
{
  "code": "CHAMBRE_INDISPONIBLE",
  "message": "La chambre 1 est indisponible pour les dates demandées",
  "correlationId": "voyage-123",
  "timestamp": "2026-11-29T10:00:00Z"
}
```

Les ressources inexistantes retournent `404`, les conflits de disponibilité `409` et les requêtes invalides `400`. Le filtre `X-Correlation-ID` conserve l'identifiant reçu (ou en génère un), le place dans le MDC sous `correlationId` et le renvoie dans la réponse.

## Collection Postman et tests

Importer `postman/Hotels.postman_collection.json`. La collection propose recherche, liste de chambres, réservation, double-booking (409), consultation et compensation (204). Le profil de développement ne demande pas de JWT.

Exécuter les tests :

```powershell
mvn test
```

Les tests unitaires couvrent le conflit de réservation, la création d'une réservation et l'annulation compensatoire.
