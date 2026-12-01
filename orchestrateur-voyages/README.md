# Orchestrateur Voyages

Microservice Java/Spring Boot qui expose l'API consommée par le frontend et orchestre les services internes Vols, Hôtels et Paiement. Il ne duplique pas leurs données : sa base ne conserve que la définition des offres de voyage (références d'identifiants externes) et l'état durable des Sagas/réservations.

## Stack

- Java 17, Spring Boot 3.4.4, Maven
- Spring MVC, Spring Data JPA
- Spring Cloud OpenFeign pour les appels déclaratifs
- Resilience4j circuit breaker et retry; timeouts Feign bornés à 1 s pour la connexion et 2 s pour la réponse
- OAuth2 Resource Server / JWT Keycloak pour l'API entrante
- Client credentials OAuth2 distincts pour les appels vers chaque service en production
- H2 en développement, PostgreSQL en production
- Springdoc OpenAPI / Swagger UI

## Lancement local

Démarrer d'abord les services métier Vols (`8081`), Hôtels (`8082`) et Paiement (`8083`). Puis depuis le dossier `orchestrateur-voyages` :

```powershell
..\vols\mvnw.cmd -f pom.xml spring-boot:run
```

Le service écoute sur `http://localhost:8080`. Le profil par défaut `dev` utilise H2 en mémoire et autorise les requêtes sans JWT pour la démonstration locale. Dans ce profil, les requêtes de réservation fournissent `userId` dans le JSON ou comme paramètre de requête. Ne pas exposer ce profil sur un réseau partagé.

Le fichier `data.sql` crée une offre de démonstration faisant référence aux données initiales des services Vols et Hôtels (`volId=1`, `hotelId=1`, `chambreId=1`). Swagger UI : `/swagger-ui.html`; OpenAPI : `/v3/api-docs`; console H2 : `/h2-console`.

## Configuration de production

Lancer avec le profil `prod` :

```powershell
..\vols\mvnw.cmd -f pom.xml spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Variables requises :

| Variable | Rôle |
|---|---|
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Connexion PostgreSQL |
| `KEYCLOAK_ISSUER_URI` | Issuer URI vérifié par l'API Resource Server |
| `KEYCLOAK_TOKEN_URI` | Endpoint token OAuth2 du realm |
| `VOLS_CLIENT_ID`, `VOLS_CLIENT_SECRET` | Client credentials pour Vols |
| `HOTELS_CLIENT_ID`, `HOTELS_CLIENT_SECRET` | Client credentials pour Hôtels |
| `PAIEMENT_CLIENT_ID`, `PAIEMENT_CLIENT_SECRET` | Client credentials pour Paiement |
| `VOLS_URL`, `HOTELS_URL`, `PAIEMENT_URL` | URLs des services; valeurs locales par défaut `8081`, `8082`, `8083` |

Configurer les clients Keycloak pour que les jetons client credentials destinés aux services contiennent l'audience correspondante (`service-vols`, `service-hotels`, `service-paiement`). Les services métier doivent aussi être configurés en profil `prod`. Les opérations de gestion des offres requièrent le scope `admin`; les réservations ne sont accessibles qu'à un utilisateur authentifié et les contrôles de propriété se basent sur le claim JWT `sub`.

En production, Hibernate utilise `ddl-auto: validate`; préparer le schéma PostgreSQL avant le démarrage.

## API publique

| Méthode | URI | Description |
|---|---|---|
| `GET` | `/api/v1/voyages?page=&size=&destination=` | Liste paginée des offres |
| `GET` | `/api/v1/voyages/{id}` | Détail agrégé : vol, hôtel, réservations et dernier paiement disponible |
| `POST` | `/api/v1/voyages` | Créer une offre (scope `admin`) |
| `PUT` | `/api/v1/voyages/{id}` | Modifier une offre (scope `admin`) |
| `DELETE` | `/api/v1/voyages/{id}` | Supprimer une offre (scope `admin`) |
| `POST` | `/api/v1/voyages/{id}/reservations` | Démarrer la Saga de réservation |
| `GET` | `/api/v1/reservations/{id}` | Suivi d'une réservation, réservé à son propriétaire |
| `POST` | `/api/v1/reservations/{id}/paiement` | Rejouer de manière idempotente le paiement d'une réservation confirmée |
| `PATCH` | `/api/v1/reservations/{id}` | Annuler avec le corps `{"statut":"ANNULEE"}` et exécuter les compensations |

Les corps de création/modification des offres utilisent `titre`, `destination`, `volId`, `hotelId`, `chambreId`, `dateArrivee`, `dateDepart`, `prixParPersonne` et `devise`. Les prix de l'offre sont par personne; le montant facturé correspond au prix multiplié par le nombre de places.

Exemple de demande de réservation :

```json
{
  "nbPlaces": 1,
  "methodePaiement": "CARTE",
  "userId": "identifiant-utilisateur-en-dev"
}
```

En production, `userId` est toujours tiré du `sub` du JWT, et non du corps de la requête.

## Saga et compensations

1. Une réservation UUID est persistée localement avec le statut `EN_COURS`.
2. L'orchestrateur réserve les places auprès de Vols et persiste l'identifiant distant.
3. Il réserve la chambre auprès d'Hôtels et persiste l'identifiant distant.
4. Il appelle Paiement avec `Idempotency-Key` égal à l'UUID de la réservation.
5. Si le paiement réussit, l'état devient `CONFIRMEE`.
6. Si un service échoue, l'orchestrateur exécute les actions disponibles à rebours : annulation Hôtel, puis annulation Vols. La réservation devient `ANNULEE` après compensation réussie. Si une compensation échoue, l'état reste récupérable et l'API répond `503`.

L'annulation d'une réservation confirmée rembourse d'abord le paiement, puis annule l'hôtel et le vol. Les appels de remboursement/annulation sont réessayables : le service Paiement traite les retries avec la même clé d'idempotence, et les services métier annulent leurs réservations sans suppression physique.

Les appels Feign transmettent `X-Correlation-ID` et obtiennent en production un jeton client credentials dédié à leur service. Les circuit breakers utilisent une fenêtre glissante de 10 appels, un seuil d'échec de 50 % et une ouverture de 10 secondes. Le retry est limité aux erreurs de service; les erreurs métier ne sont pas rejouées.

## Erreurs

Les réponses d'erreur applicatives utilisent le format :

```json
{
  "code": "PAYMENT_REFUSED",
  "message": "Le service Paiement a refusé la transaction",
  "correlationId": "voyage-123",
  "timestamp": "2026-12-01T12:00:00Z"
}
```

Codes notables : `400` requête invalide, `401` JWT manquant/invalide, `402` paiement refusé, `403` accès interdit, `404` ressource absente, `409` conflit métier, `503` service aval ou circuit breaker indisponible.

## Tests et Postman

```powershell
..\vols\mvnw.cmd -f pom.xml test
```

`postman/Orchestrateur.postman_collection.json` fournit les séquences de réservation réussie, paiement idempotent, annulation/remboursement et paiement refusé à `402`. Le dernier scénario utilise un voyage dont le prix dépasse le plafond du service Paiement; observer le log `Exécution de la compensation` pour vérifier la Saga inverse.
