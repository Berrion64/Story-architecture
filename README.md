# Story L6 — Lancer la partie

Projet autonome (Java 17, Maven, **Jersey 3 / JAX-RS**, serveur Grizzly) qui réalise la story **L6** du document
« Stories — Joueur et Lobby (API RPG) », avec l'architecture vue dans « REST, HTTP et Jersey ».

## 1. Pourquoi cette story (Personne E)

| Lien avec ce que fait E | Détail |
|---|---|
| Le lancement **crée le groupe de la partie** | Ce groupe est exactement `Partie.getGroupe()`, utilisé par E pour le repos, la distribution d'XP et le butin. |
| Le lancement est **journalisé** | Premier événement du journal de la partie (« La partie commence avec Thorin, Eldrin. ») : c'est le contrat `logEvenement` que E livre en premier. Ici, le port s'appelle `EventLog`. |
| La partie démarre hors combat | E autorise le repos et l'équipement tant qu'aucun combat n'est actif. |

## 2. Besoin

**En tant qu'**hôte d'un lobby, **je veux** lancer la partie quand les joueurs sont prêts, **afin de** commencer l'aventure avec le groupe.

## 3. Critères d'acceptation → tests

| Critère (document des stories) | Où | Test |
|---|---|---|
| Seul l'hôte peut lancer | `Lobby.requireHost` | `LobbyTest.seulLHotePeutLancer`, `LobbyGameResourceTest.unMembreQuiNEstPasLHote_403` |
| Prêts = chaque membre a sélectionné un héros | `Lobby.requireEveryoneReady` | `LobbyTest.onNePeutPasLancerTantQuUnMembreNAPasSelectionneDeHeros`, `LobbyGameResourceTest.unMembreSansHeros_409` |
| De 1 à 4 joueurs | `Lobby` (au plus 4) et `Game.launch` (1 à 4) | `LobbyTest.unePartiePeutEtreLanceeAvecUnSeulJoueur`, `GameTest.unePartieSeLanceDe1A4Heros` |
| Le groupe = exactement les héros sélectionnés | `Lobby.start` retourne les héros sélectionnés | `LobbyTest.lHoteLanceLaPartie_leGroupeEstExactementLesHerosSelectionnes`, `LobbyGameResourceTest.lHoteLanceLaPartie_201AvecLocationEtLeGroupe` |
| Après le lancement, plus personne ne rejoint, quitte ou change de héros | `LobbyState.STARTED` (vérifié par L3, L4 et L5) | `LaunchGameUseCaseTest.lancerCreeLaPartieAvecLeGroupe_verrouilleLeLobby_etJournaliseLeDebut` |
| Une partie lancée ne peut pas être relancée | `Lobby.requireNotStarted` | `LobbyTest.unePartieDejaLanceeNePeutPasEtreRelancee`, `LobbyGameResourceTest.relancerUnePartie_409` |
| Deux lancements simultanés ne créent qu'une partie | `Lobby.start` synchronisé | `LaunchGameUseCaseTest.deuxLancementsSimultanesNeCreentQuUnePartie` |
| Le début de la partie est journalisé (§16 du projet) | `LaunchGameUseCase` + port `EventLog` | `LobbyGameResourceTest.leDebutDeLaPartieEstJournalise` |
| Sans jeton valide : 401 | `Authentication` | `LobbyGameResourceTest.sansJeton_401` |

## 4. Route

`POST /lobbies/{lobbyId}/game` — en-tête `Authorization: Bearer <jeton>`, aucun corps.

POST sur une sous-ressource nommée : lancer est une **action métier** qui crée une ressource (la partie), pas un
simple changement d'état du lobby (présentation REST, diapo 11 : pas de `PATCH { "state": "STARTED" }`).

Renvoyé — `201 Created`, en-tête `Location: /games/g-1`
```json
{
  "id": "g-1",
  "lobbyId": "l-12",
  "heroes": [
    { "id": "h-3", "name": "Thorin", "playerId": "p-7f3a" },
    { "id": "h-8", "name": "Eldrin", "playerId": "p-91bc" }
  ]
}
```

Erreurs — toujours `{ "error": "...", "description": "..." }`, jamais de trace de pile

| Situation | Code | error | Exception |
|---|---|---|---|
| Jeton absent ou inconnu | 401 | `NOT_AUTHENTICATED` | `NotAuthenticatedException` |
| Le joueur n'est pas l'hôte | 403 | `NOT_HOST` | `NotHostException` |
| Lobby inexistant | 404 | `LOBBY_NOT_FOUND` | `LobbyNotFoundException` |
| Un membre n'a pas sélectionné de héros | 409 | `PLAYERS_NOT_READY` | `PlayersNotReadyException` |
| Partie déjà lancée | 409 | `GAME_ALREADY_STARTED` | `GameAlreadyStartedException` |
| Tout autre problème (bogue) | 500 | `INTERNAL_ERROR` | `UnexpectedExceptionMapper` |

Ordre des vérifications (**à confirmer avec le client**) : 401 → lobby (404) → partie déjà lancée (409) → hôte (403) → prêts (409).

## 5. Architecture (présentation « REST, HTTP et Jersey »)

```
epic/lobby/
├─ api/            LobbyGameResource (mince), GameResponse, GameHeroResponse, GameMapper,
│                  DomainExceptionMapper, UnexpectedExceptionMapper (filet 500), ErrorResponse
├─ application/    LaunchGameUseCase, LaunchGameCommand, GameOutput, GameHeroOutput,
│                  Authentication (port), NotAuthenticatedException
├─ domain/         Lobby (agrégat), Member, LobbyHero, Game (entité), LobbyId/PlayerId/HeroId/GameId,
│                  ports LobbyRepository, GameRepository, EventLog, exceptions du domaine
├─ infrastructure/ dépôts en mémoire, InMemoryEventLog, InMemoryAuthentication, DemoData
├─ installer/      LobbyInstaller : seul endroit qui assemble les classes concrètes
└─ Main            démarre Grizzly sur http://localhost:8080/
```

Trajet : `POST` → `GameMapper.toCommand` → `LaunchGameCommand` → `LaunchGameUseCase.execute`
(`lobby.start` → `Game.launch` → sauvegarde → journal) → `GameOutput` → `GameMapper` → `201 Created` + `Location`.

## 6. Règles des séances appliquées

| Règle | Dans le code |
|---|---|
| Zéro commentaire | Aucun commentaire; les noms portent l'intention (`requireEveryoneReady`, `heroNames`). |
| Pas de setters, Tell, Don't Ask | `lobby.start(caller)` : le lobby vérifie ses règles et passe lui-même à `STARTED`. |
| Objet valide dès sa création | `Game.launch` refuse 0 ou plus de 4 héros; `Lobby` refuse 0 ou plus de 4 membres. |
| Entité / Value Object | `Lobby` et `Game` sont des entités; `LobbyId`, `GameId`, `Member`, `LobbyHero` sont des Value Objects immuables. |
| Exceptions de domaine + exception mapper | Une exception par règle; le domaine ne connaît pas HTTP. |
| 201 + Location (présentation REST) | `Response.created(location).entity(...)`. |
| DIP / ports | `EventLog` cache le journal : on branchera celui de E sans toucher au use case (patron Adapter). |
| Concurrence | `Lobby.start` est synchronisé; testé avec 8 lancements simultanés. |

## 7. Intégration avec l'équipe

| Port | Fourni par | À l'intégration |
|---|---|---|
| `Authentication` | J2 (connexion) | Vérifier le vrai jeton. |
| `LobbyRepository` | L1 à L6 | Même agrégat `Lobby` que L5 (fusionner : L6 ajoute `start`, L5 ajoute `selectHero`). |
| `GameRepository` | B (parties) | Créer la vraie `Partie` de B avec le groupe (`heroes`) : c'est elle que E utilise ensuite. |
| `EventLog` | **E** | Adapter vers `Journal.logEvenement(partieId, message)` de E. |

## 8. Lancer

```bash
mvn test
```

```bash
mvn exec:java
```

Données de démonstration (`DemoData`) : lobby `l-12` prêt (Aria hôte avec Thorin, Bram avec Eldrin), lobby `l-15`
pas prêt (Cara sans héros), jetons `jeton-aria`, `jeton-bram`, `jeton-cara`.

```bash
curl -i -X POST http://localhost:8080/lobbies/l-12/game -H "Authorization: Bearer jeton-aria"
```

```bash
curl -i -X POST http://localhost:8080/lobbies/l-12/game -H "Authorization: Bearer jeton-bram"
```

```bash
curl -i -X POST http://localhost:8080/lobbies/l-15/game -H "Authorization: Bearer jeton-cara"
```

## 9. Glossaire (langage ubiquitaire FR → code)

lancer la partie → `start` / `LaunchGameUseCase` · partie → `Game` · groupe → `heroes` · hôte → `hostId` ·
prêts → `requireEveryoneReady` · journal des événements → `EventLog`.
Le code est en anglais parce que les routes, les champs JSON et les codes d'erreur validés par le client le sont.
