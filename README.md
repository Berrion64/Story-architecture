# API RPG — Story L4 : Quitter un lobby

Projet Java 21, Maven, Jakarta REST / Jersey 3 et Grizzly. Ce livrable contient uniquement la fonctionnalité HTTP de la story L4 : un joueur authentifié peut quitter son propre lobby.

## Démarrer

Depuis le dossier :

```bash
mvn test
mvn exec:java
```

Le serveur démarre sur `http://localhost:8080/`. Il s'agit d'une API REST : la racine `/` n'est pas une page Web.

## Authentification de démonstration

La route exige l'en-tête `Authorization: Bearer <jeton>`. Le filtre vérifie le jeton et place l'identifiant du joueur dans le `SecurityContext`. Cette implémentation en mémoire sert à la démonstration ; elle doit être remplacée par le vérificateur de jetons prévu dans le module d'authentification lors de l'intégration.

| Joueur | Jeton de démonstration |
|---|---|
| p-7f3a | `demo-token-p-7f3a` |
| p-91bc | `demo-token-p-91bc` |
| p-c204 | `demo-token-p-c204` |
| p-d555 | `demo-token-p-d555` |

Un lobby de démonstration `l-12` est créé au démarrage. Aria (`p-7f3a`) est l'hôte et Bram (`p-91bc`) est membre.

## Story L4 — Quitter un lobby

```http
DELETE /lobbies/l-12/players/p-91bc
Authorization: Bearer demo-token-p-91bc
```

Réponse attendue : `204 No Content`, sans corps. Le joueur dans le chemin doit correspondre au joueur authentifié. Un joueur ne peut donc pas retirer un autre joueur.

Règles métier prises en charge :
- le joueur doit être membre du lobby ;
- le joueur ne peut quitter que son propre lobby ;
- si l'hôte quitte alors qu'il reste des membres, le rôle d'hôte est transféré au membre arrivé le plus tôt ;
- si le dernier membre quitte, le lobby passe à l'état `FERME` ;
- un lobby dont la partie est déjà démarrée ne peut pas être quitté.

## Erreurs HTTP

| Situation | HTTP | Code |
|---|---:|---|
| Jeton absent ou invalide | 401 | `NOT_AUTHENTICATED` |
| Lobby inexistant | 404 | `LOBBY_NOT_FOUND` |
| Retirer un autre joueur | 403 | `FORBIDDEN` |
| Joueur absent du lobby | 404 | `PLAYER_NOT_IN_LOBBY` |
| Partie déjà démarrée | 409 | `GAME_ALREADY_STARTED` |
| Lobby fermé | 409 | `LOBBY_CLOSED` |

Les erreurs sont converties en réponses HTTP par les `ExceptionMapper` de la couche API. Les erreurs inattendues deviennent `500 INTERNAL_ERROR` ; leur détail est journalisé côté serveur, pas envoyé au client.

## Architecture

```text
epic/lobby/
├── src/main/java/com/rpg/lobby/
│   ├── api/                 Ressource DELETE, sécurité et ExceptionMapper
│   ├── application/         QuitterLobbyUseCase et exceptions
│   ├── domain/              Lobby, états et exceptions métier
│   │   └── repository/      Port LobbyRepository
│   ├── infrastructure/      Adaptateurs en mémoire
│   ├── installer/           Assemblage des dépendances et enregistrement Jersey
│   └── Main.java            Démarrage Grizzly sur le port 8080
└── src/test/java/           Tests unitaires L4
```

La ressource Jersey lit le lobby, le joueur du chemin et l'identité authentifiée, appelle `QuitterLobbyUseCase`, puis retourne `204`. Les règles de transfert d'hôte et de fermeture du lobby sont dans l'entité `Lobby`. Le use case dépend de l'interface `LobbyRepository`, et non de l'adaptateur en mémoire.

## Tests

Les tests utilisent JUnit 5, Truth et Mockito. Ils couvrent le retrait du joueur, le refus de retirer un autre joueur, le lobby inexistant, le joueur absent, le lobby dont la partie est démarrée et la fermeture après le départ du dernier membre. Les tests de domaine couvrent aussi le transfert du rôle d'hôte.

```bash
mvn test
```
