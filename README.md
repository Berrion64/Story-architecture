# API RPG — L3 : Rejoindre un lobby

Projet Java 21, Maven, Jakarta REST / Jersey 3 et Grizzly.

## Démarrer

Depuis `epic/lobby` :

```bash
mvn test
mvn exec:java
```

Le serveur démarre sur `http://localhost:8080/`.

## Authentification de démonstration

La route exige `Authorization: Bearer <jeton>`. Le filtre Jersey vérifie le jeton à chaque requête et place l'identifiant du joueur dans le `SecurityContext`. Le vérificateur en mémoire est une démonstration à remplacer par celui de J2.

| Joueur | Pseudonyme | Jeton de démonstration |
|---|---|---|
| p-7f3a | Aria | demo-token-p-7f3a |
| p-91bc | Bram | demo-token-p-91bc |
| p-c204 | Mira | demo-token-p-c204 |
| p-d555 | Kael | demo-token-p-d555 |

Le lobby `l-12` est créé au démarrage avec Aria comme hôte.

## Route L3

```http
POST /lobbies/l-12/players
Authorization: Bearer demo-token-p-91bc
Accept: application/json
```

Aucun corps. Le joueur est déterminé par le jeton. La réponse est `201 Created`, avec `Location: /lobbies/l-12/players/p-91bc` et la représentation JSON du lobby mise à jour.

## Erreurs

| Situation | HTTP | error |
|---|---:|---|
| Jeton absent ou invalide | 401 | NOT_AUTHENTICATED |
| Lobby inexistant | 404 | LOBBY_NOT_FOUND |
| Lobby plein | 409 | LOBBY_FULL |
| Déjà membre du lobby | 409 | ALREADY_MEMBER |
| Déjà dans un autre lobby ouvert | 409 | ALREADY_IN_LOBBY |
| Partie lancée | 409 | GAME_ALREADY_STARTED |

Toutes les erreurs utilisent une représentation JSON avec `error` et `description`. Les exceptions métier sont traduites dans la couche API ; le domaine ne dépend pas de Jersey.

## Architecture

`api` contient la ressource Jersey, les DTO et les `ExceptionMapper`. `application` contient `RejoindreLobbyUseCase`. `domain` contient `Lobby`, ses règles et le port `LobbyRepository`. `infrastructure` contient les adaptateurs en mémoire. `installer` assemble les dépendances et enregistre les composants Jersey. `Main` démarre Grizzly.

Le `PlayerDirectory` en mémoire fournit les pseudonymes de démonstration. Il devra être remplacé par un adaptateur vers le module Joueur lors de l'intégration.

## Tests

JUnit 5, Truth et Mockito. Les règles sont testées avec le vrai domaine ; le use case est testé seul avec un mock du port `LobbyRepository`. Les tests suivent Given / When / Then et vérifient aussi qu'aucune sauvegarde n'a lieu lorsqu'une règle refuse l'action.
