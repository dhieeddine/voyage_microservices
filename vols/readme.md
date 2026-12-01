# Microservice VOLS

## Présentation

`vols` est un microservice métier Java/Spring Boot chargé de consulter les vols et de gérer les réservations de places. Il expose une API REST versionnée sous `/api/v1` et est destiné à être appelé par le microservice Orchestrateur.

| Composant | Technologie |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot 4.1.3 |
| API | Spring MVC, JSON |
| Persistance | Spring Data JPA / Hibernate |
| Base de développement | H2 en mémoire |
| Base de production | PostgreSQL |
| Sécurité de production | OAuth2 Resource Server, JWT Keycloak |
| Documentation API | Springdoc OpenAPI / Swagger UI |

## Organisation du code

Le code applicatif se trouve sous `src/main/java/com/enit/vols/` :

- `config/` : sécurité, documentation OpenAPI et filtre de correlation ID.
- `controller/` : contrôleurs REST des vols et réservations.
- `dto/` : objets d'entrée et de sortie de l'API.
- `domain/` : entités JPA et statut des réservations.
- `repository/` : accès aux données.
- `service/` : logique métier et transactions.
- `exception/` : exceptions métier et formatage centralisé des erreurs.

## Modèle métier

### Vol

Un vol contient son numéro, son départ, sa destination, ses horaires, son prix et le nombre de places disponibles. Le champ `version` est géré par JPA avec `@Version` pour détecter les mises à jour concurrentes.

### Réservation

Une réservation référence un vol et contient l'identifiant utilisateur, le nombre de places, la date de réservation et un statut :

- `CONFIRMEE` après une réservation validée ;
- `ANNULEE` après compensation.

### Concurrence et compensation

La réservation verrouille la ligne du vol avec un verrou pessimiste pendant la vérification et la décrémentation des places. Si le nombre demandé dépasse la disponibilité, l'API renvoie une erreur `VOL_COMPLET` avec le statut HTTP `409 Conflict`.

L'annulation est une compensation métier : elle passe une réservation confirmée à `ANNULEE` et restitue ses places. Une nouvelle annulation de la même réservation ne restitue pas les places une seconde fois.

## API REST

Toutes les routes sont préfixées par `/api/v1`. Les dates utilisent le format ISO-8601, par exemple `2030-05-10T08:00:00`.

| Méthode | Route | Description |
|---|---|---|
| `GET` | `/api/v1/vols` | Liste les vols ; filtres facultatifs `depart` et `destination` |
| `GET` | `/api/v1/vols/{id}` | Consulte un vol |
| `POST` | `/api/v1/vols` | Crée un vol |
| `PUT` | `/api/v1/vols/{id}` | Modifie un vol |
| `POST` | `/api/v1/vols/{volId}/reservations` | Réserve des places |
| `GET` | `/api/v1/reservations-vol/{id}` | Consulte une réservation |
| `DELETE` | `/api/v1/reservations-vol/{id}` | Annule une réservation (compensation, sans suppression physique) |

Exemple de création d'une réservation :

```http
POST /api/v1/vols/1/reservations
Content-Type: application/json

{
  "userId": "utilisateur-123",
  "nbPlaces": 2
}
```

Les corps de requête sont validés : les champs textuels requis ne peuvent pas être vides, le nombre de places doit être positif, et le prix et la disponibilité doivent être positifs ou nuls. La date d'arrivée d'un vol doit être postérieure à sa date de départ.

## Réponses d'erreur

Les erreurs traitées par l'API utilisent le format suivant :

```json
{
  "code": "VOL_COMPLET",
  "message": "Places insuffisantes pour le vol 1",
  "timestamp": "2026-11-27T21:30:00Z"
}
```

Les ressources inexistantes renvoient `404`, les conflits de disponibilité `409` et les requêtes invalides `400`.

## Configuration et lancement

Le port HTTP par défaut est `8081`. Le profil par défaut est `dev`.

### Développement

```powershell
.\mvnw.cmd spring-boot:run
```

Le profil `dev` utilise une base H2 en mémoire nommée `volsdb`, crée le schéma au démarrage et charge cinq vols de démonstration depuis `src/main/resources/data.sql`. La console H2 est disponible sur `/h2-console`. L'authentification est désactivée dans ce profil : ne pas exposer ce mode sur un environnement partagé ou de production.

### Production

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=prod
```

Le profil `prod` active la validation des JWT via l'issuer Keycloak et utilise PostgreSQL. Il attend les variables d'environnement suivantes :

| Variable | Description |
|---|---|
| `DATABASE_URL` | URL JDBC PostgreSQL, par exemple `jdbc:postgresql://hote:5432/vols` |
| `DATABASE_USERNAME` | Utilisateur de la base |
| `DATABASE_PASSWORD` | Mot de passe de la base |
| `KEYCLOAK_ISSUER_URI` | URL issuer du realm Keycloak |

La configuration Hibernate de production utilise `ddl-auto: validate` : le schéma PostgreSQL doit donc être créé ou migré avant le démarrage. La création et la migration du schéma ne sont pas incluses dans ce service.

En production, toutes les routes nécessitent un JWT valide. La création et la modification des vols nécessitent en plus le rôle `ADMIN`, lu depuis `realm_access.roles` dans le jeton Keycloak.

## Correlation ID

Le filtre `CorrelationIdFilter` lit le header `X-Correlation-ID`. Si sa valeur est absente ou invalide, il en génère un. La valeur retenue est placée dans le MDC sous la clé `correlationId` pendant le traitement de la requête et renvoyée dans le header de réponse `X-Correlation-ID`.

## Documentation OpenAPI

Lorsque le service est démarré, la spécification OpenAPI est accessible sur `/v3/api-docs` et Swagger UI sur `/swagger-ui/index.html`.

## Tests

Exécuter les tests avec :

```powershell
.\mvnw.cmd test
```

`ReservationVolServiceTest` vérifie la décrémentation des places lors d'une réservation réussie ainsi que le rejet d'une réservation lorsque les places sont insuffisantes.
