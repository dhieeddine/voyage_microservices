# Déploiement local avec Docker Compose

Cette configuration conteneurise les quatre services Java 17 et les exécute sur un réseau Docker commun :

| Service | Port | Accès local |
|---|---:|---|
| Orchestrateur | 8080 | `http://localhost:8080` |
| Vols | 8081 | `http://localhost:8081` (boucle locale seulement) |
| Hôtels | 8082 | `http://localhost:8082` (boucle locale seulement) |
| Paiement | 8083 | `http://localhost:8083` (boucle locale seulement) |

## Prérequis

- Docker Desktop démarré avec le moteur Linux Containers
- Docker Compose v2 (`docker-compose` ou `docker compose`)
- Accès réseau pour télécharger les images et dépendances Maven au premier build

## Démarrer l'ensemble

Dans PowerShell :

```powershell
cd "D:\Desktop\service web"
docker-compose up --build -d
docker-compose ps
```

Le premier build peut prendre quelques minutes. Les images compilent chaque projet en multi-stage, puis exécutent uniquement le JAR sous Java 17 et un utilisateur non privilégié. Chaque conteneur expose un health check Spring Actuator.

Vérifier l'API :

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod http://localhost:8080/api/v1/voyages
```

Swagger UI : `http://localhost:8080/swagger-ui.html`. Les URL internes des services sont résolues par Docker Compose (`http://vols:8081`, `http://hotels:8082`, `http://paiement:8083`).

## Arrêter et consulter les logs

```powershell
docker-compose logs -f orchestrateur
docker-compose logs -f vols hotels paiement
docker-compose down
```

`docker compose down` ne supprime pas les images. Pour reconstruire après une modification de code :

```powershell
docker-compose up --build -d
```

## Limites du profil Compose fourni

Le fichier Compose est une configuration de démonstration locale : il utilise le profil `dev` et des bases H2 en mémoire. Les données H2 sont perdues au redémarrage des conteneurs. Les endpoints métiers des services sont ouverts dans ce profil; seuls les ports des services métier sont liés à `127.0.0.1`, tandis que l'Orchestrateur est exposé sur le port 8080.

Pour une mise en production, ne pas déployer cette configuration telle quelle. Utiliser PostgreSQL persistant et le profil `prod`, créer les schémas avant le démarrage (les profils de production utilisent `ddl-auto: validate`), fournir les secrets via un gestionnaire de secrets, configurer Keycloak et vérifier les audiences JWT respectives (`service-vols`, `service-hotels`, `service-paiement`). L'Orchestrateur doit obtenir les jetons client credentials pour ses trois clients. Exposer uniquement l'Orchestrateur via TLS et garder les services métier et leurs bases sur un réseau privé.

Le fichier `.env.example` ne contient aucun secret. Ne jamais déposer de secret réel dans les fichiers Compose ou dans le contrôle de version.
