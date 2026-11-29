# BTP Location

Plateforme de mise en relation pour la location de matériel BTP (lancement : Sénégal).

| Dossier    | Contenu                                                                  |
|------------|--------------------------------------------------------------------------|
| `backend/` | API REST Java 21 / Spring Boot 4 — monolithe modulaire, JWT, PostgreSQL, Flyway |
| `mobile/`  | Application Flutter (Android / iOS) branchée sur l'API                   |

L'interface web Angular d'administration viendra dans un dossier `web/`.

## Démarrage rapide

```bash
# 1. Base PostgreSQL (crée aussi la base de test btp_location_test)
docker compose up -d

# 2. API sur http://localhost:8080 — Swagger : http://localhost:8080/swagger-ui.html
cd backend && ./mvnw spring-boot:run

# 3. Application mobile (émulateur Android)
cd mobile && flutter run
```

## Backend

Modules (un paquet par domaine, sous `sn.btplocation`) :

- `auth` — inscription et connexion (téléphone ou e-mail), émission du JWT.
- `user` — comptes (particulier ou entreprise), rôles `USER` / `ADMIN`, profil (`GET /api/users/me`).
- `catalog` — catégories et équipements. Un équipement = une ligne (RG01). Seul le propriétaire peut le modifier (RG08).
- `shared` — sécurité (filtre JWT, configuration), erreurs au format `application/problem+json`, pagination.

Les modules ne partagent pas leurs entités : `Equipment` référence son propriétaire par `ownerId`.

### Endpoints du socle

| Méthode | Chemin                          | Accès        |
|---------|---------------------------------|--------------|
| POST    | `/api/auth/register`            | public       |
| POST    | `/api/auth/login`               | public       |
| GET     | `/api/users/me`                 | connecté     |
| GET     | `/api/categories`               | public       |
| POST    | `/api/categories`               | ADMIN        |
| GET     | `/api/equipments?q=&categoryId=&region=&page=&size=` | public |
| GET     | `/api/equipments/{id}`          | public       |
| GET     | `/api/me/equipments`            | connecté     |
| POST    | `/api/equipments`               | connecté     |
| PUT     | `/api/equipments/{id}`          | propriétaire |
| POST    | `/api/equipments/{id}/disable` · `/enable` | propriétaire |

### Configuration (variables d'environnement)

| Variable               | Défaut (dev)                                   |
|------------------------|------------------------------------------------|
| `DB_URL`               | `jdbc:postgresql://localhost:5432/btp_location` |
| `DB_USERNAME` / `DB_PASSWORD` | `btp` / `btp`                           |
| `JWT_SECRET`           | valeur de dev — **à remplacer en production** (≥ 32 caractères) |
| `JWT_EXPIRATION`       | `PT24H`                                        |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200`                        |

### Tests

Tests d'intégration sur une vraie base PostgreSQL (`btp_location_test`, créée par `docker compose`) :

```bash
cd backend && ./mvnw verify
```

### Migrations

Flyway, dans `backend/src/main/resources/db/migration`. `V1` crée `users`, `equipment_categories` (avec les 8 catégories de départ) et `equipments`.

## Prochaines étapes (phasage du cahier des charges)

1. Photos d'équipement (`EquipmentImage`) et stockage des fichiers.
2. Publications : configuration tarifaire, `EquipmentListing`, paiement, activation, expiration, renouvellement. La recherche publique filtrera alors sur les publications `ACTIVE`.
3. Disponibilités, demandes de visite, notifications.
4. Signalements, modération, journal d'audit, interface Angular.
