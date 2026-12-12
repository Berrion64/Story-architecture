# Story L2 — Consulter les lobbys

Ajoutée sur la base de la story L5 (même agrégat `Lobby`, même représentation, mêmes erreurs), comme le
demande la section « Intégration avec l'équipe » ci-dessous (`LobbyRepository` partagé de L1 à L6). Projet en Java 21.

## Besoin

**En tant que** joueur, **je veux** voir les lobbys que je peux rejoindre et le détail d'un lobby, **afin de** choisir où jouer.

## Critères d'acceptation → tests

| Critère (document des stories) | Où | Test |
|---|---|---|
| La liste montre les lobbys ouverts qui ont encore de la place, avec l'identifiant de l'hôte et le nombre de joueurs sur 4 | `ListJoinableLobbiesUseCase`, `Lobby.isJoinable` | `ListJoinableLobbiesUseCaseTest.laListeMontreLesLobbysOuvertsAvecLHoteEtLeNombreDeJoueursSur4`, `GetLobbyResourceTest.listerLesLobbys_200AvecLesLobbysQuOnPeutRejoindre` |
| Un lobby plein, fermé ou dont la partie est lancée n'apparaît pas dans la liste | `Lobby.isJoinable` (seulement `OPEN` et pas plein) | `ListJoinableLobbiesUseCaseTest.unLobbyPleinNApparaitPas`, `unLobbyDontLaPartieEstLanceeNApparaitPas`, `unLobbyEstRejoignableSeulementSIlEstOuvertEtPasPlein` |
| Le détail montre l'hôte, l'état, et pour chaque membre son pseudonyme et son héros sélectionné | `GetLobbyUseCase`, `LobbyOutputAssembler` | `GetLobbyUseCaseTest.laConsultationMontreLHoteLesMembresLeursHerosEtLesPlacesLibres`, `GetLobbyResourceTest.consulterUnLobby_200AvecHoteMembresHerosEtPlacesLibres` |
| Le courriel des autres joueurs n'est jamais montré | représentations (aucun champ `email`) | `GetLobbyResourceTest.leCourrielNApparaitJamais` |
| Lobby inexistant : 404 `LOBBY_NOT_FOUND` | `LobbyRepository.get` | `GetLobbyUseCaseTest.unLobbyInexistantEstIntrouvable`, `GetLobbyResourceTest.consulterUnLobbyInexistant_404` |
| Sans jeton valide : 401 `NOT_AUTHENTICATED` | `Authentication` | `GetLobbyResourceTest.listerLesLobbysSansJeton_401`, `consulterUnLobbySansJeton_401` |

## Routes

`GET /lobbies` — en-tête `Authorization: Bearer <jeton>`. Renvoyé : `200 OK`
```json
[
  { "id": "l-12", "hostId": "p-7f3a", "playerCount": 2, "maxPlayers": 4 },
  { "id": "l-15", "hostId": "p-c204", "playerCount": 1, "maxPlayers": 4 }
]
```

`GET /lobbies/{lobbyId}` — en-tête `Authorization: Bearer <jeton>`. Renvoyé : `200 OK` et la représentation du lobby
(même format que L5).

Erreurs : `NOT_AUTHENTICATED` (401) et `LOBBY_NOT_FOUND` (404), déjà définies par L5. Aucune nouvelle erreur.

## Essayer

Données de démonstration : Cara (`jeton-cara`) n'est pas membre de `l-12` (Aria hôte, Bram).

```bash
curl -i http://localhost:8080/lobbies -H "Authorization: Bearer jeton-cara"
```

```bash
curl -i http://localhost:8080/lobbies/l-12 -H "Authorization: Bearer jeton-cara"
```

---

# Story L5 — Sélectionner un héros

Projet autonome (Java 21, Maven, **Jersey 3 / JAX-RS**, serveur Grizzly) qui réalise la story **L5** du document
« Stories — Joueur et Lobby (API RPG) », avec l'architecture vue dans « REST, HTTP et Jersey ».

## 1. Pourquoi cette story (Personne E)

| Lien avec ce que fait E | Détail |
|---|---|
| Héros « déjà engagé dans une partie en cours » | C'est exactement ce que le port `DepotParties.trouverPartieDuHeros` de E sait déjà répondre. Ici, le port s'appelle `ActiveGames`. |
| Le héros sélectionné devient un membre du groupe | Le groupe est ce que E utilise pour le repos, la distribution d'XP et l'attribution du butin. |
| Prépare L6 | Les joueurs sont « prêts » quand chacun a sélectionné un héros (règle de L6). |

## 2. Besoin

**En tant que** membre d'un lobby, **je veux** sélectionner un de mes héros, **afin de** l'inclure dans le groupe de l'aventure.

## 3. Critères d'acceptation → tests

| Critère (document des stories) | Où | Test |
|---|---|---|
| Un membre sélectionne un héros qu'il a créé; les autres membres voient ce choix dans le lobby | `Lobby.selectHero`, représentation du lobby | `LobbyTest.unMembreSelectionneUnDeSesHeros_etLesAutresLeVoient`, `LobbyResourceTest.selectionnerSonHeros_renvoie200EtLeLobbyAJour` |
| Un seul héros sélectionné : une nouvelle sélection remplace la précédente | `Member.select` | `LobbyTest.uneNouvelleSelectionRemplaceLaPrecedente` |
| Seulement ses propres héros | `Lobby.requireOwnedBy` | `LobbyTest.unJoueurNePeutPasSelectionnerLeHerosDUnAutre`, `LobbyResourceTest.selectionnerLeHerosDUnAutreJoueur_403` |
| Seulement pour lui-même | `SelectHeroUseCase.requireActingForSelf` | `SelectHeroUseCaseTest.selectionnerPourUnAutreJoueurEstInterdit`, `LobbyResourceTest.selectionnerPourUnAutreJoueur_403` |
| Un héros déjà engagé dans une partie en cours est refusé | `Lobby.requireAvailable` + port `ActiveGames` | `LobbyTest.unHerosDejaEngageDansUnePartieEnCoursEstRefuse`, `LobbyResourceTest.herosDejaDansUnePartieEnCours_409` |
| Une fois la partie lancée, personne ne change de héros | `Lobby.requireNotStarted` | `LobbyTest.uneFoisLaPartieLanceePersonneNeChangeDeHeros`, `LobbyResourceTest.partieDejaLancee_409` |
| Le courriel des joueurs n'apparaît jamais | représentation du lobby (aucun champ `email`) | `LobbyResourceTest.leCourrielNApparaitJamaisDansLaReponse` |
| Sans jeton valide : 401 | `Authentication` | `LobbyResourceTest.sansJeton_401` |

## 4. Route

`PUT /lobbies/{lobbyId}/players/{playerId}/hero` — en-tête `Authorization: Bearer <jeton>`

PUT est le bon verbe : la sélection **remplace** la précédente et refaire la même requête laisse le même état (idempotent).

Envoyé
```json
{ "heroId": "h-3" }
```

Renvoyé — `200 OK`
```json
{
  "id": "l-12",
  "state": "OPEN",
  "hostId": "p-7f3a",
  "players": [
    { "playerId": "p-7f3a", "pseudonym": "Aria", "hero": { "id": "h-3", "name": "Thorin" } },
    { "playerId": "p-91bc", "pseudonym": "Bram", "hero": null }
  ],
  "availableSeats": 2
}
```

Erreurs — toujours `{ "error": "...", "description": "..." }`, jamais de trace de pile

| Situation | Code | error | Exception |
|---|---|---|---|
| `heroId` absent ou vide, corps absent, JSON illisible | 400 | `INVALID_REQUEST` | Bean Validation (`@NotBlank`, `@NotNull @Valid`), `MalformedJsonExceptionMapper` |
| Jeton absent ou inconnu | 401 | `NOT_AUTHENTICATED` | `NotAuthenticatedException` |
| Sélection pour un autre joueur | 403 | `FORBIDDEN` | `ActingForAnotherPlayerException` |
| Héros d'un autre joueur | 403 | `FORBIDDEN` | `HeroNotOwnedException` |
| Lobby inexistant | 404 | `LOBBY_NOT_FOUND` | `LobbyNotFoundException` |
| Héros inexistant | 404 | `HERO_NOT_FOUND` | `HeroNotFoundException` |
| Joueur pas membre de ce lobby | 404 | `PLAYER_NOT_IN_LOBBY` | `PlayerNotInLobbyException` |
| Héros déjà dans une partie en cours | 409 | `HERO_IN_GAME` | `HeroInGameException` |
| Partie déjà lancée | 409 | `GAME_ALREADY_STARTED` | `GameAlreadyStartedException` |
| Tout autre problème (bogue) | 500 | `INTERNAL_ERROR` | `UnexpectedExceptionMapper` (détail dans le journal du serveur seulement) |

Ordre des vérifications (le document ne le fixe pas, **à confirmer avec le client**) : corps invalide (400) → jeton (401) → lobby (404) →
pour soi-même (403) → héros (404) → partie lancée (409) → membre (404) → propriétaire (403) → héros en partie (409).

## 5. Architecture (présentation « REST, HTTP et Jersey »)

```
epic/lobby/
├─ api/            LobbyResource (mince), SelectHeroRequest (DTO + Bean Validation), LobbyResponse…,
│                  LobbyMapper, DomainExceptionMapper, ValidationExceptionMapper,
│                  MalformedJsonExceptionMapper, UnexpectedExceptionMapper (filet 500), ErrorResponse
├─ application/    SelectHeroUseCase, SelectHeroCommand, LobbyOutput, LobbyOutputAssembler,
│                  Authentication (port), NotAuthenticatedException, ActingForAnotherPlayerException
├─ domain/         Lobby (agrégat), Member, LobbyHero, LobbyId/PlayerId/HeroId (Value Objects),
│                  ports LobbyRepository, HeroCatalog, PlayerDirectory, ActiveGames, exceptions du domaine
├─ infrastructure/ dépôts en mémoire, InMemoryAuthentication, DemoData
├─ installer/      LobbyInstaller : seul endroit qui assemble les classes concrètes et les enregistre dans Jersey
└─ Main            démarre Grizzly sur http://localhost:8080/
```

Trajet d'une requête : JSON → `SelectHeroRequest` (DTO, validé) → `LobbyMapper.toCommand` → `SelectHeroCommand` →
`SelectHeroUseCase.execute` (le domaine travaille) → `LobbyOutput` → `LobbyMapper.toResponse` → `200 OK`.

**HTTP s'arrête à la couche api.** Le domaine lance `HeroInGameException`; il ne sait pas ce qu'est un 409.
C'est `DomainExceptionMapper` (couche api) qui traduit chaque exception en code et en statut.

## 6. Règles des séances appliquées

| Règle | Dans le code |
|---|---|
| Zéro commentaire (séance 2) | Aucun commentaire; les noms portent l'intention (`requireOwnedBy`, `requireAvailable`). |
| Pas de setters, comportements explicites (séance 1) | `lobby.selectHero(...)`, `member.select(hero)`; aucun `setXxx`. |
| Objet valide dès sa création (séance 1) | `Lobby` refuse 0 ou plus de 4 membres; `LobbyId`, `PlayerId`, `HeroId`, `LobbyHero` refusent une valeur vide. |
| Value Objects / Primitive Obsession | Identifiants typés au lieu de `String`; `Member` et `LobbyHero` immuables. |
| Agrégat / Tell, Don't Ask | On demande au `Lobby` de sélectionner; il protège toutes les règles dans l'ordre. |
| Plusieurs représentations d'un même concept (séance 2, diapos 89-90) | `LobbyHero` = la vue du héros dont le lobby a besoin (id, nom, propriétaire), pas le `Heros` complet de A. |
| Exceptions de domaine + exception mapper | Une exception par règle; aucun try/catch dans la ressource. |
| DIP / ports | Le domaine dépend de `HeroCatalog`, `ActiveGames`, `PlayerDirectory`, `LobbyRepository`; l'infrastructure les implémente. |
| Concurrence | Les méthodes de `Lobby` sont synchronisées : deux sélections simultanées ne corrompent pas le lobby. |

## 7. Intégration avec l'équipe

| Port | Fourni par | À l'intégration |
|---|---|---|
| `Authentication` | J2 (connexion) | Vérifier le vrai jeton (JWT ou jeton en mémoire). |
| `PlayerDirectory` | J1 (comptes) | Retrouver le pseudonyme du joueur. |
| `HeroCatalog` | A (héros) | Traduire le `Heros` de A en `LobbyHero` (id, nom, propriétaire). |
| `ActiveGames` | B (parties) / **E** | Brancher sur `DepotParties.trouverPartieDuHeros(heroId).isPresent()` de E, en ne gardant que les parties non terminées. |
| `LobbyRepository` | L1 à L6 | Même agrégat `Lobby` pour toutes les stories du lobby (fusionner avec L6). |

## 8. Lancer

```bash
mvn test
```

```bash
mvn exec:java
```

Données de démonstration (`DemoData`) : lobby `l-12` (Aria hôte, Bram), jetons `jeton-aria` et `jeton-bram`,
héros d'Aria `h-3` Thorin et `h-4` Lyra, héros de Bram `h-8` Eldrin et `h-9` Garrok (déjà dans une partie en cours).

```bash
curl -i -X PUT http://localhost:8080/lobbies/l-12/players/p-7f3a/hero -H "Content-Type: application/json" -H "Authorization: Bearer jeton-aria" -d '{"heroId":"h-3"}'
```

```bash
curl -i -X PUT http://localhost:8080/lobbies/l-12/players/p-91bc/hero -H "Content-Type: application/json" -H "Authorization: Bearer jeton-bram" -d '{"heroId":"h-9"}'
```

## 9. Glossaire (langage ubiquitaire FR → code)

lobby → `Lobby` · membre → `Member` · hôte → `hostId` · héros sélectionné → `selectedHero` ·
sélectionner → `selectHero` · partie en cours → `ActiveGames` · joueur → `PlayerId` · pseudonyme → `pseudonym`.
Le code est en anglais parce que les routes, les champs JSON et les codes d'erreur validés par le client le sont.
