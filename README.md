## Stories

| Story | Description | Statut |
|---|---|---|
| E1 | Catalogue des équipements | Implémentée, authentification à intégrer |
| E2 | Détail d'un équipement | Implémentée, authentification à intégrer |
| P1 | Lancer une partie | À faire |
| P2 | Consulter une partie | À faire |
| P3 | Minimum 2 joueurs | À faire |

## Routes API

| Méthode | Route | Description | Statut HTTP |
|---|---|---|---|
| GET | /equipment | Consulter le catalogue | 200 |
| GET | /equipment/{equipmentId} | Consulter un équipement | 200, 404 |

### Consulter le catalogue

```http
GET /equipment
```

### Consulter un équipement

```http
GET /equipment/longsword
```

Réponse HTTP 200 :

```json
{
    "id": "longsword",
    "name": "Épée longue",
    "type": "WEAPON",
    "damageDie": "1d8",
    "ability": "STRENGTH"
}
```

### Équipement inexistant

Réponse HTTP 404 :

```json
{
    "error": "EQUIPMENT_NOT_FOUND",
    "description": "Equipment not found: unknown-equipment"
}
```
## Tests

Les tests utilisent JUnit 5, Truth, Mockito et JerseyTest.

| Couche | Nombre de tests |
|---|---:|
| Domain | 20 |
| Infrastructure | 19 |
| Application | 15 |
| API - ResponseMapper | 4 |
| API - JerseyTest | 20 |
| Total | 78 |

Exécution des tests :

```bash
mvn clean test
```

## Limites actuelles

L'authentification de la story J2 n'est pas encore intégrée.

Les routes de consultation des équipements fonctionnent
actuellement sans jeton Bearer.

La validation du jeton et les réponses HTTP 401
NOT_AUTHENTICATED restent à intégrer.

## Gestion des branches

- main : branche principale d'intégration.
- feature/* : branches de développement des stories.

Chaque story est développée dans une branche dédiée.
Les modifications sont intégrées dans main par Pull Request.
Les commits suivent la convention Conventional Commits.
