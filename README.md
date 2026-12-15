# API RPG — Projet de synthèse

## 1. Présentation

Projet réalisé dans le cadre du cours 420-310-MV — Architecture de logiciel, au Cégep Marie-Victorin.

Cette application est une API REST permettant de gérer un jeu de rôle comprenant des joueurs, des héros, des lobbies, des équipements, des parties et un système de combat.

Le projet regroupe les stories développées pendant la session ainsi que les fonctionnalités du projet de synthèse.

## 2. Technologies utilisées

- Java 21 — Eclipse Temurin
- Maven
- Jersey
- Grizzly
- JUnit 5
- Mockito
- IntelliJ IDEA
- Git et GitHub
- JSON
- Authentification par Bearer Token

## 3. Installation

Cloner le dépôt :

```bash
git clone https://github.com/Berrion64/Story-architecture.git
cd Story-architecture
```

Pour consulter précisément la version remise :

```bash
git checkout remise
```

Ouvrir le projet dans IntelliJ IDEA, sélectionner Java 21 comme SDK et charger les dépendances Maven à partir du fichier `pom.xml`.

## 4. Compilation et tests

Exécuter :

```bash
mvn clean package
```

Pour exécuter uniquement les tests :

```bash
mvn test
```

Ces opérations peuvent également être exécutées depuis le panneau Maven, dans la section Lifecycle d'IntelliJ IDEA.

## 5. Démarrage de l'application

Exécuter la classe `Main.java` principale du projet dans IntelliJ IDEA.

L'API est accessible localement à l'adresse :

```text
http://localhost:8080
```

Les données sont conservées en mémoire. Les joueurs, les héros, les lobbies et les parties créés pendant une exécution ne sont donc pas conservés après le redémarrage du serveur.

## 6. Architecture du projet

Le projet utilise les principes de la Clean Architecture et du Domain-Driven Design.

| Couche | Responsabilité |
|---|---|
| API | Ressources REST, requêtes, réponses et gestion des erreurs HTTP |
| Application | Cas d'utilisation et coordination des opérations |
| Domain | Entités, objets-valeurs et règles métier |
| Infrastructure | Persistance en mémoire et adaptateurs techniques |
| Installer | Assemblage et enregistrement des dépendances |

Le code source se trouve dans `src/main/java`.

Les tests automatisés se trouvent dans `src/test/java`.

Les principales fonctionnalités sont regroupées dans les packages associés aux joueurs, aux héros, aux lobbies, aux équipements, aux parties et au combat.

## 7. Fonctionnalités principales

### Joueurs

- Création d'un compte.
- Authentification.
- Gestion des sessions et des accès.

### Héros

- Création et consultation des héros.
- Caractéristiques et classes.
- Points de vie et points de magie.
- Expérience et progression.
- Inventaire et équipements.

### Lobbies

- L1 — Créer un lobby.
- L2 — Rejoindre un lobby.
- L3 — Consulter les lobbies.
- L4 — Quitter un lobby.
- L5 — Sélectionner un héros.
- L6 — Démarrer une partie.

### Équipements

- E1 — Consulter le catalogue des équipements.
- E2 — Consulter un équipement précis.

### Parties

- P1 — Lancer une partie chacun pour soi.
- P2 — Consulter une partie.
- P3 — Exiger un minimum de deux joueurs pour une partie chacun pour soi.

### Projet de synthèse

- Parties coopératives.
- Rencontres contre des créatures.
- Gestion de l'initiative et des tours.
- Attaques et défense.
- Système de magie.
- Gestion des équipements et des potions.
- Récompenses et expérience.
- Repos et récupération.
- Journal des événements.

## 8. Modes de jeu

L'application distingue deux modes de jeu afin de faire coexister les stories et le projet de synthèse.

| Caractéristique | COOPERATIVE | FREE_FOR_ALL |
|---|---|---|
| Contexte | Projet de synthèse | Stories de partie |
| Nombre de joueurs | 1 à 4 | 2 à 4 |
| Adversaires | Créatures | Autres héros |
| Mode par défaut | Oui | Non |

Démarrer une partie coopérative :

```http
POST /lobbies/{lobbyId}/game
```

Démarrer une partie chacun pour soi :

```http
POST /lobbies/{lobbyId}/game?mode=FREE_FOR_ALL
```

Le minimum de deux joueurs imposé par P3 s'applique au mode FREE_FOR_ALL.

## 9. Principales routes REST

### Joueurs et authentification

| Méthode | Route | Description |
|---|---|---|
| POST | /players | Créer un joueur |
| POST | /sessions | Authentifier un joueur |

### Héros

| Méthode | Route | Description |
|---|---|---|
| POST | /players/{playerId}/heroes | Créer un héros |

### Lobbies

| Méthode | Route | Description |
|---|---|---|
| POST | /lobbies | Créer un lobby |
| GET | /lobbies | Consulter les lobbies |
| GET | /lobbies/{lobbyId} | Consulter un lobby |
| POST | /lobbies/{lobbyId}/players | Rejoindre un lobby |
| DELETE | /lobbies/{lobbyId}/players/{playerId} | Quitter un lobby |
| PUT | /lobbies/{lobbyId}/players/{playerId}/hero | Sélectionner un héros |
| POST | /lobbies/{lobbyId}/game | Démarrer une partie |

### Équipements

| Méthode | Route | Description |
|---|---|---|
| GET | /equipment | Consulter le catalogue |
| GET | /equipment/{equipmentId} | Consulter un équipement |

### Parties et combats coopératifs

| Méthode | Route | Description |
|---|---|---|
| GET | /games/{gameId} | Consulter une partie |
| GET | /games/{gameId}/encounters | Consulter les rencontres |
| POST | /games/{gameId}/encounters/{encounterId}/combat | Démarrer un combat |
| GET | /games/{gameId}/combat | Consulter le combat |
| POST | /games/{gameId}/combat/actions | Effectuer une action |
| POST | /games/{gameId}/combat/end-turn | Terminer le tour |

### Inventaire

| Méthode | Route | Description |
|---|---|---|
| GET | /heros/{herosId}/inventaire | Consulter l'inventaire |
| POST | /heros/{herosId}/inventaire/{objetId}/equiper | Équiper un objet |
| POST | /heros/{herosId}/inventaire/{objetId}/utiliser | Utiliser un objet |
| DELETE | /heros/{herosId}/inventaire/{objetId} | Jeter un objet |

### Récompenses, repos et journal

| Méthode | Route | Description |
|---|---|---|
| POST | /parties/{partieId}/repos | Effectuer un repos |
| POST | /parties/{partieId}/rencontres/{rencontreId}/recompenses | Récupérer les récompenses |
| GET | /parties/{partieId}/butin | Consulter le butin |
| POST | /parties/{partieId}/butin/{butinId}/attribuer | Attribuer un objet |
| GET | /parties/{partieId}/journal | Consulter le journal |

## 10. Authentification

La création d'un joueur et l'ouverture d'une session sont accessibles sans authentification.

Les routes protégées nécessitent un token obtenu avec `POST /sessions`.

Le token doit être transmis dans l'en-tête HTTP :

```http
Authorization: Bearer TOKEN
```

## 11. Exemple de démonstration avec PowerShell

### 11.1. Initialisation

```powershell
$base = "http://localhost:8080"
```

### 11.2. Créer un joueur

```powershell
Invoke-RestMethod -Method Post -Uri "$base/players" -ContentType "application/json" -Body (@{
    pseudonym = "Alice"
    email = "alice@example.com"
    password = "TestPassword123!"
} | ConvertTo-Json)
```

### 11.3. Authentifier le joueur

```powershell
$session = Invoke-RestMethod -Method Post -Uri "$base/sessions" -ContentType "application/json" -Body (@{
    email = "alice@example.com"
    password = "TestPassword123!"
} | ConvertTo-Json)

$playerId = $session.playerId
$headers = @{ Authorization = "Bearer $($session.token)" }
```

### 11.4. Tester E1 et E2

Consulter le catalogue :

```powershell
Invoke-RestMethod -Method Get -Uri "$base/equipment" -Headers $headers
```

Consulter une épée longue :

```powershell
Invoke-RestMethod -Method Get -Uri "$base/equipment/longsword" -Headers $headers
```

Consulter un équipement inexistant :

```powershell
Invoke-RestMethod -Method Get -Uri "$base/equipment/unknown-equipment" -Headers $headers
```

Résultats attendus : HTTP 200 pour les deux premières requêtes et HTTP 404 pour la dernière.

### 11.5. Créer un héros

```powershell
$hero = Invoke-RestMethod -Method Post -Uri "$base/players/$playerId/heroes" -Headers $headers -ContentType "application/json" -Body (@{
    name = "Arthur"
    species = "HUMAN"
    heroClass = "WARRIOR"
    strength = 14
    dexterity = 14
    constitution = 14
    intelligence = 10
    wisdom = 10
    charisma = 10
} | ConvertTo-Json)

$heroId = $hero.id
```

### 11.6. Créer un lobby

```powershell
$lobby = Invoke-RestMethod -Method Post -Uri "$base/lobbies" -Headers $headers

$lobbyId = $lobby.id
```

### 11.7. Sélectionner le héros

```powershell
Invoke-RestMethod -Method Put -Uri "$base/lobbies/$lobbyId/players/$playerId/hero" -Headers $headers -ContentType "application/json" -Body (@{
    heroId = $heroId
} | ConvertTo-Json)
```

### 11.8. Tester P3

Essayer de démarrer une partie chacun pour soi avec un seul joueur :

```powershell
Invoke-RestMethod -Method Post -Uri "$base/lobbies/$lobbyId/game?mode=FREE_FOR_ALL" -Headers $headers
```

Résultat attendu : HTTP 409 — NOT_ENOUGH_PLAYERS.

### 11.9. Démarrer une partie coopérative

```powershell
$game = Invoke-RestMethod -Method Post -Uri "$base/lobbies/$lobbyId/game" -Headers $headers

$gameId = $game.id
```

### 11.10. Consulter la partie

```powershell
Invoke-RestMethod -Method Get -Uri "$base/games/$gameId" -Headers $headers | ConvertTo-Json -Depth 10
```

## 12. Démonstration des stories P1, P2 et P3

Pour tester le mode chacun pour soi :

1. Créer deux joueurs et authentifier chacun.
2. Créer un héros pour chaque joueur.
3. Créer un lobby avec le premier joueur.
4. Sélectionner son héros.
5. Essayer de démarrer une partie FREE_FOR_ALL avec un seul joueur : HTTP 409.
6. Faire rejoindre le deuxième joueur.
7. Sélectionner son héros.
8. Démarrer la partie avec l'hôte : HTTP 201.
9. Consulter la partie avec chaque participant : HTTP 200.
10. Essayer de consulter la partie avec un joueur extérieur : HTTP 403.

Le lancement utilise la route :

```http
POST /lobbies/{lobbyId}/game?mode=FREE_FOR_ALL
```

La consultation utilise la route :

```http
GET /games/{gameId}
```

## 13. Démonstration du combat coopératif

À partir d'une partie coopérative créée précédemment, consulter les rencontres :

```powershell
Invoke-RestMethod -Method Get -Uri "$base/games/$gameId/encounters" -Headers $headers
```

Démarrer la patrouille gobeline :

```powershell
$encounterId = "patrouille-gobeline"

$combat = Invoke-RestMethod -Method Post -Uri "$base/games/$gameId/encounters/$encounterId/combat" -Headers $headers
```

Consulter les participants :

```powershell
$combat.participants | Format-Table id,name,team,hitPoints,armorClass,alive
```

Si le combat est toujours en cours et que le héros peut agir, sélectionner une créature vivante :

```powershell
$target = $combat.participants | Where-Object {
    $_.team -eq "CREATURES" -and $_.alive -eq $true
} | Select-Object -First 1
```

Effectuer une attaque :

```powershell
$resultat = Invoke-RestMethod -Method Post -Uri "$base/games/$gameId/combat/actions" -Headers $headers -ContentType "application/json" -Body (@{
    type = "ATTAQUER"
    targetId = $target.id
} | ConvertTo-Json)

$resultat | ConvertTo-Json -Depth 10
```

Terminer le tour si le combat est toujours en cours :

```powershell
$combat = Invoke-RestMethod -Method Post -Uri "$base/games/$gameId/combat/end-turn" -Headers $headers
```

Les créatures jouent automatiquement leurs tours.

Consulter l'état du combat :

```powershell
$combat = Invoke-RestMethod -Method Get -Uri "$base/games/$gameId/combat" -Headers $headers

$combat | ConvertTo-Json -Depth 10
```

Le combat se poursuit jusqu'à la victoire des héros ou des créatures.

Après une victoire, récupérer les récompenses :

```powershell
Invoke-RestMethod -Method Post -Uri "$base/parties/$gameId/rencontres/$encounterId/recompenses" -Headers $headers
```

Consulter le journal :

```powershell
Invoke-RestMethod -Method Get -Uri "$base/parties/$gameId/journal?page=0&taille=20" -Headers $headers
```

## 14. Codes HTTP principaux

| Code | Signification |
|---|---|
| 200 | Requête réussie |
| 201 | Ressource créée |
| 204 | Opération réussie sans contenu |
| 400 | Requête invalide |
| 401 | Authentification requise ou invalide |
| 403 | Accès interdit |
| 404 | Ressource inexistante |
| 409 | Conflit avec l'état actuel |
| 422 | Données non conformes à une règle métier |

## 15. Organisation Git

Le développement du projet repose sur les branches suivantes :

- `main` : version finale remise.
- `dev` : branche d'intégration.
- Branches de feature : développement des stories.

Les fonctionnalités sont intégrées à l'aide de Pull Requests.

## 16. Version remise

La version officielle du projet est identifiée par le tag `remise`, placé sur le commit final de la branche `main`.

Les contributions individuelles et la répartition des stories sont documentées dans le PDF de remise de l'équipe.