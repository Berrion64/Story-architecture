## P1 — Lancer une partie

### Route REST

`POST /lobbies/{lobbyId}/game`

### Fonctionnalités implémentées

- Vérification de l'existence du lobby.
- Vérification que le joueur est l'hôte.
- Vérification que tous les joueurs ont sélectionné un héros.
- Vérification qu'aucune partie n'a déjà été lancée.
- Création d'une partie en mode FREE_FOR_ALL.
- Initialisation de l'état IN_PROGRESS.
- Restauration des points de vie des participants.
- Génération d'un identifiant unique.
- Conservation de la partie dans un repository en mémoire.
- Demande de verrouillage du lobby par le port LobbyGateway.
- Conversion des données en réponse JSON.

### Réponses HTTP

| Statut | Code |
|---|---|
| 201 | Created |
| 401 | NOT_AUTHENTICATED |
| 403 | NOT_HOST |
| 404 | LOBBY_NOT_FOUND |
| 409 | PLAYERS_NOT_READY |
| 409 | GAME_ALREADY_STARTED |

### Architecture

Le module Game respecte la séparation en quatre couches :

- Domain : entités, objets de valeur, interfaces et exceptions métier.
- Application : cas d'utilisation, commandes, DTO, mappers et ports d'intégration.
- Infrastructure : repository en mémoire et générateur d'identifiants.
- API : ressource REST, mapper JSON et mappers d'exceptions.

### Tests

109 tests sont prévus pour le module Game :

- Domaine : 43 tests.
- Repository : 11 tests.
- Générateur d'identifiants : 3 tests.
- StartGameUseCase : 14 tests.
- GameOutputMapper : 11 tests.
- GameResponseMapper : 14 tests.
- GameResource : 13 tests.

### Intégration restante

- Intégrer l'authentification J2.
- Implémenter les adaptateurs LobbyGateway et HeroGateway.
- Intégrer le verrouillage réel du lobby.
- Synchroniser les points de vie avec le module Hero.
- Garantir l'atomicité du lancement.
- Enregistrer la route REST dans ApplicationContext.
- Appliquer la règle du minimum de deux joueurs dans P3.

Le module est développé indépendamment en attendant l'intégration des modules des autres membres de l'équipe.