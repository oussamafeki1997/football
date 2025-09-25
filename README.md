# Projet Football API

API REST de gestion d'équipes de football et de leurs joueurs.

## 1. Objectif
Fournir:
- Endpoint GET paginé + triable pour lister les équipes avec leurs joueurs.
- Endpoint POST pour créer une équipe avec ou sans joueurs associés.

## 2. Architecture (couches)
```
controller  -> Exposition REST (aucune logique métier complexe)
service     -> Logique métier + validations fonctionnelles + orchestration
repository  -> Accès aux données (Spring Data JPA)
entity      -> Modèle de persistance (JPA / Hibernate)
dto         -> Objets d'échange API (Records immuables)
mapper      -> Conversion entity -> DTO
exception   -> Exceptions fonctionnelles + handler global (mapping HTTP)
```

## 3. Choix techniques et justification
| Choix | Raison |
|-------|--------|
| Spring Boot 3 | Démarrage rapide, auto-config, support natif pour records & Java 17 |
| Java 17 LTS | Version stable et supportée par Spring Boot 3 |
| JPA / Hibernate | Abstraction ORM standard, pagination & tri intégrés |
| PostgreSQL | Base relationnelle robuste, dialecte optimisé par défaut |
| H2 (profil test) | Tests isolés sans dépendance à PostgreSQL |
| DTO Records | Immutabilité, sérialisation compacte, lisibilité |
| EntityGraph sur `findAll` | Chargement maîtrisé des joueurs sans N+1 |
| Exception Handler global | Format homogène des erreurs JSON |

## 4. Pré-requis
- JDK 17
- Maven Wrapper (fourni) ou Maven >= 3.9
- PostgreSQL en local (port par défaut 5432) avec base `football_db` créée

Création manuelle de la base (exemple psql) :
```bash
psql -U postgres -c "CREATE DATABASE football_db;"
```

## 5. Modèle de données simplifié
```
Team (id, name, acronym, budget, players[])
Player (id, name, position, team_id)
```
Règles :
- `name` et `acronym` uniques (contraintes DB + contrôles fonctionnels)
- Budget >= 0.00
- Joueurs optionnels à la création

## 6. Endpoints
### 6.1. Lister les équipes
```
GET /api/teams?page=0&size=5&sort=name,asc&sort=budget,desc
```
Tri autorisé : `name`, `acronym`, `budget` (asc/desc). Par défaut tri par `name` asc.

Exemple de réponse :
```json
{
  "content": [
    {
      "id": 1,
      "name": "Team A",
      "acronym": "TA",
      "budget": 100000.00,
      "players": [ {"id": 10, "name": "Player X", "position": "ATT"} ]
    }
  ],
  "totalElements": 5,
  "totalPages": 3,
  "size": 5,
  "number": 0
}
```

### 6.2. Créer une équipe
```
POST /api/teams
Content-Type: application/json
{
  "name": "Paris Saint Germain",
  "acronym": "PSG",
  "budget": 100000000.00,
  "players": [
    {"name": "Mbappe", "position": "ATT"},
    {"name": "Donnarumma", "position": "GK"}
  ]
}
```
Réponse : 201 Created + Location.

### 6.3. Format d'erreur
```json
{
  "code": "VALIDATION_ERROR",
  "message": "Invalid request",
  "details": {"budget": "must be greater than or equal to 0.00"},
  "timestamp": "2025-09-25T12:00:00Z"
}
```
Codes : VALIDATION_ERROR, INVALID_ARGUMENT, DUPLICATE, INTERNAL_ERROR.

## 7. Sécurité / Robustesse
- Limitation `size` (1..100)
- Liste blanche tri
- Cascade + orphanRemoval joueurs
- Transactions service

## 8. Structure du code
```
src/main/java
  └─ org/example/football
       ├─ controller/TeamController.java
       ├─ service/TeamService.java
       ├─ repository/TeamRepository.java
       ├─ entity/{Team,Player}.java
       ├─ dto/{CreateTeamRequest,TeamDto,PlayerDto}.java
       ├─ mapper/TeamMapper.java
       ├─ exception/{DuplicateResourceException,GlobalExceptionHandler}.java
       └─ FootballApplication.java
```

## 9. Tests
### 9.1 Unitaires (service)
- Création / duplication / tri / tri invalide
### 9.2 Intégration (controller)
- MockMvc + H2 mémoire (profil test)

Exécution :
```bash
./mvnw test
```

## 10. Configuration test (H2)
`src/test/resources/application-test.properties` => base mémoire + `create-drop`.

## 11. Variables d'environnement (prod)
| Nom | Exemple |
|-----|---------|
| DB_PASSWORD | (secret) |
| SERVER_PORT | 8080 |

## 12. Qualité & Maintenabilité
- Records DTO
- Mapper unique
- Validation en entrée
- Tests scénarios critiques

---
Pour toute extension ou question : ouvrir une issue interne ou commenter le README.
