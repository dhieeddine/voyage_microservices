# Microservice Paiement

Microservice métier interne du système de réservation de voyages. Il traite les paiements simulés, conserve leur état et garantit qu'une même requête idempotente ne crée pas plusieurs paiements. En production, il est destiné à être appelé par l'orchestrateur avec un JWT Keycloak portant l'audience `service-paiement`.

## Stack et lancement

- Java 17, Spring Boot 3.4.4, Maven
- Spring Web, Spring Data JPA, Spring Security OAuth2 Resource Server
- H2 en mémoire en profil `dev`; PostgreSQL en profil `prod`
- Springdoc OpenAPI / Swagger UI

Depuis le dossier `paiement` :

```powershell
mvn spring-boot:run
```

Le service écoute sur `http://localhost:8083`. Le profil par défaut `dev` utilise H2 en mémoire et ne demande pas de JWT ; ce mode est réservé au développement local.

La documentation Swagger UI est disponible sur `http://localhost:8083/swagger-ui.html`, et le schéma OpenAPI sur `/v3/api-docs`. La console H2 se trouve sur `/h2-console`.

## Configuration de production

Lancer avec le profil `prod` :

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Configurer au préalable :

| Variable | Description |
|---|---|
| `DATABASE_URL` | URL JDBC PostgreSQL, par exemple `jdbc:postgresql://localhost:5432/paiement` |
| `DATABASE_USERNAME` | Utilisateur PostgreSQL |
| `DATABASE_PASSWORD` | Mot de passe PostgreSQL |
| `KEYCLOAK_ISSUER_URI` | Issuer URI du realm Keycloak |

Le JWT doit avoir une signature et un issuer valides, ainsi que l'audience `service-paiement`. L'endpoint de démonstration d'administration requiert le rôle `ADMIN` dans `realm_access.roles`. Hibernate est configuré en `validate` en production : le schéma doit être créé avant le lancement.

## API

| Méthode | URI | Résultat |
|---|---|---|
| `POST` | `/api/v1/paiements` | Crée ou rejoue un paiement idempotent : `201`, `400`, `402`, `409` |
| `GET` | `/api/v1/paiements/{id}` | Consulte un paiement : `200`, `404` |
| `POST` | `/api/v1/paiements/{id}/remboursement` | Rembourse une fois : `200`, `404`, `409` |
| `POST` | `/api/v1/admin/paiements/{id}/fail` | Force un paiement en échec pour la démonstration |

Exemple :

```http
POST /api/v1/paiements
Content-Type: application/json
Idempotency-Key: 6638f5a1-8c31-419a-9b6b-927f8bdc44c7
X-Correlation-ID: voyage-123

{
  "reservationId": "reservation-123",
  "montant": 250.00,
  "devise": "TND",
  "methodePaiement": "CARTE"
}
```

Le header `Idempotency-Key` est obligatoire et doit contenir un UUID. La requête est identifiée par son contenu canonique (`reservationId`, montant, devise et méthode) : réutiliser une clé avec un contenu différent renvoie `409`.

## Décision d'idempotence

La clé et le hash de la requête sont enregistrés avant le traitement. Une contrainte unique en base protège l'enregistrement concurrent de la même clé. Le paiement et la réponse idempotente sont ensuite persistés dans une même transaction.

| État de la clé | Comportement |
|---|---|
| Absente de la requête | `400 Bad Request` |
| UUID invalide | `400 Bad Request` |
| Jamais enregistrée | Réserve la clé, traite le paiement, puis stocke la réponse |
| `PENDING` | `409 Conflict` : paiement en cours |
| `SUCCESS` | Rejoue le même corps et le même statut HTTP `201`, sans recréer de paiement |
| `FAILED` | Rejoue l'erreur initiale avec le statut HTTP `402` |
| Clé connue mais contenu différent | `409 Conflict` |

La simulation attend 200 ms. Un montant supérieur à `10000` est persisté comme `FAILED` et produit une réponse `402 Payment Required`. Les montants nuls ou négatifs sont rejetés en validation (`400`).

Les remboursements verrouillent le paiement : le premier remboursement fait passer son statut à `REFUNDED`; les appels répétés renvoient le paiement déjà remboursé sans effectuer une nouvelle opération.

## Erreurs et correlation ID

Les erreurs applicatives utilisent le format :

```json
{
  "code": "IDEMPOTENCY_CONFLICT",
  "message": "Paiement en cours de traitement",
  "correlationId": "voyage-123",
  "timestamp": "2026-11-29T10:00:00Z"
}
```

Le filtre lit `X-Correlation-ID`, génère un UUID si le header est absent ou invalide, le place dans le MDC sous `correlationId` et le renvoie dans la réponse.

## Collection Postman et tests

Importer `postman/Paiement.postman_collection.json` dans Postman. Les variables de collection pointent par défaut vers `http://localhost:8083`. La collection couvre le paiement réussi, le retry avec la même clé, le refus au-dessus du plafond et les remboursements répétés.

Lancer les tests avec :

```powershell
mvn test
```

Les tests vérifient le replay sans retraitement, l'absence de clé, le refus au-delà du plafond et l'idempotence du remboursement.
