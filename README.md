# Story H3 — Consulter un héros

Ajoutée sur la base des stories H1 et H2 (même agrégat `Hero`, même `HeroRepository`, mêmes erreurs). Projet en Java 21.

## H3 — Consulter un héros

**En tant que** joueur, **je veux** voir la fiche complète d'un de mes héros, **afin de** connaître ses
caractéristiques, ses points de vie et son équipement.

### Critères d'acceptation → tests

| Critère | Où | Test |
|---|---|---|
| Fiche complète d'un héros du joueur connecté | `GetHeroUseCase`, `HeroResource.getHero` | `GetHeroUseCaseTest.execute_heroOfTheCaller_returnsItsSheet`, `GetHeroUseCaseTest.execute_asksTheRepositoryForTheRequestedHero`, `GetHeroUseCaseTest.execute_heroOfTheOtherPlayerSeenByItsOwner_isReturned`, `HeroResourceTest.getHero_heroOfTheConnectedPlayer_returns200WithTheFullSheet`, `HeroResourceTest.getHero_anotherHeroOfTheSamePlayer_returnsItsOwnSheet`, `HeroResourceTest.getHero_followingTheLocationOfACreatedHero_returnsTheSameSheet` |
| Un héros blessé garde ses points de vie actuels | `HeroRepository`, `HeroOutputAssembler` | `InMemoryHeroRepositoryTest.get_woundedHero_keepsItsCurrentHitPoints`, `GetHeroUseCaseTest.execute_woundedHero_keepsItsCurrentHitPoints` |
| Héros inexistant : 404 `HERO_NOT_FOUND` | `HeroRepository.get`, `HeroNotFoundException` | `InMemoryHeroRepositoryTest.findById_savedHero_returnsThatHero`, `InMemoryHeroRepositoryTest.findById_unknownId_isEmpty`, `InMemoryHeroRepositoryTest.findById_aRefusedHero_isEmpty`, `InMemoryHeroRepositoryTest.get_unknownId_isNotFound`, `GetHeroUseCaseTest.execute_unknownHero_isNotFound`, `HeroResourceTest.getHero_unknownHero_returns404` |
| Héros d'un autre joueur : 403 `FORBIDDEN`, sans révéler la fiche | `Hero.ensureOwnedBy`, `HeroNotOwnedException` | `HeroTest.ensureOwnedBy_itsOwner_doesNothing`, `HeroTest.ensureOwnedBy_anotherPlayer_isRefused`, `GetHeroUseCaseTest.execute_heroOfAnotherPlayer_isRefused`, `HeroResourceTest.getHero_heroOfAnotherPlayer_returns403`, `HeroResourceTest.getHero_heroOfAnotherPlayer_doesNotRevealItsSheet`, `HeroResourceTest.getHero_playerWithoutHeroAskingForAnExistingHero_returns403` |
| Sans jeton valide : 401, avant même de chercher le héros | `Authentication` | `HeroResourceTest.getHero_withoutToken_returns401`, `HeroResourceTest.getHero_unknownToken_returns401`, `HeroResourceTest.getHero_unknownHeroWithoutToken_returns401`, `HeroResourceTest.getHero_heroOfAnotherPlayerWithoutToken_returns401` |
| Réponse en JSON | `@Produces(APPLICATION_JSON)` | `HeroResourceTest.getHero_returnsJson` |

Un héros blessé ne peut pas être créé par l'API (les points de vie ne changent qu'avec les combats, plus tard) : ce
cas est testé au niveau du dépôt et du cas d'utilisation, pas dans `HeroResourceTest`.

### Route

`GET /heroes/{heroId}` — en-tête `Authorization: Bearer <jeton>`

Renvoyé — `200 OK` et la même fiche que celle de `POST /heroes` (voir H1). Un héros blessé garde ses points de vie
actuels ; ils ne sont pas remis au maximum.

### Erreurs ajoutées

| Situation | Code | error | Exception |
|---|---|---|---|
| Identifiant de héros vide | 400 | `INVALID_REQUEST` | `InvalidIdentifierException` |
| Jeton absent ou inconnu | 401 | `NOT_AUTHENTICATED` | `NotAuthenticatedException` |
| Le héros existe mais appartient à un autre joueur | 403 | `FORBIDDEN` | `HeroNotOwnedException` |
| Aucun héros avec cet identifiant | 404 | `HERO_NOT_FOUND` | `HeroNotFoundException` |

Ordre des vérifications (le document ne le fixe pas, **à confirmer avec le client**) : jeton (401) → héros (404) →
propriétaire (403). Une erreur 403 ne montre jamais la fiche du héros.

---

## H2 — Lister mes héros

**En tant que** joueur, **je veux** voir la liste de mes héros, **afin de** choisir celui avec lequel jouer.

### Critères d'acceptation → tests

| Critère | Où | Test |
|---|---|---|
| Seulement les héros du joueur connecté | `HeroRepository.findAllOwnedBy`, `ListHeroesUseCase` | `InMemoryHeroRepositoryTest.findAllOwnedBy_heroesOfSeveralPlayers_returnsOnlyThoseOfTheOwner`, `InMemoryHeroRepositoryTest.findAllOwnedBy_playerWhoseNeighbourHasHeroes_returnsAnEmptyList`, `ListHeroesUseCaseTest.execute_asksTheRepositoryForTheHeroesOfTheCaller`, `HeroResourceTest.listHeroes_returnsOnlyTheHeroesOfTheConnectedPlayer`, `HeroResourceTest.listHeroes_aHeroCreatedByAnotherPlayer_isNotListed` |
| Du plus ancien au plus récent | `InMemoryHeroRepository` (ordre d'insertion) | `InMemoryHeroRepositoryTest.findAllOwnedBy_playerWithHeroes_returnsThemFromTheOldestToTheNewest`, `ListHeroesUseCaseTest.execute_playerWithHeroes_returnsASummaryOfEachHero`, `HeroResourceTest.listHeroes_playerWithHeroes_returns200WithTheirSummariesFromTheOldestToTheNewest`, `HeroResourceTest.listHeroes_afterACreation_theNewHeroComesLast` |
| Chaque entrée : `id`, `name`, `species`, `heroClass`, `level` | `HeroOutputAssembler.summaryFrom`, `HeroSummaryResponse` | `HeroOutputAssemblerTest.summaryFrom_exposesTheFieldsOfTheHeroList`, `HeroResourceTest.listHeroes_doesNotExposeTheFullSheets` |
| Aucun héros : 200 et tableau vide | `ListHeroesUseCase` | `InMemoryHeroRepositoryTest.findAllOwnedBy_playerWithoutHero_returnsAnEmptyList`, `ListHeroesUseCaseTest.execute_playerWithoutHero_returnsAnEmptyList`, `HeroResourceTest.listHeroes_playerWithoutHero_returns200WithAnEmptyArray` |
| Un héros refusé à la création n'apparaît pas | `InMemoryHeroRepository.save` | `InMemoryHeroRepositoryTest.findAllOwnedBy_aRefusedHero_isNotListed` |
| Sans jeton valide : 401 | `Authentication` | `HeroResourceTest.listHeroes_withoutToken_returns401`, `HeroResourceTest.listHeroes_unknownToken_returns401` |
| Réponse en JSON | `@Produces(APPLICATION_JSON)` | `HeroResourceTest.listHeroes_returnsJson` |

### Route

`GET /heroes` — en-tête `Authorization: Bearer <jeton>`

Renvoyé — `200 OK` et un tableau JSON des héros du joueur connecté seulement, du plus ancien au plus récent. Le tableau
est vide (`[]`) si le joueur n'a aucun héros. La liste ne contient pas la fiche complète (voir
`GET /heroes/{heroId}`). Pas de pagination.

```json
[
  { "id": "h-3", "name": "Thorin", "species": "DWARF", "heroClass": "WARRIOR", "level": 1 },
  { "id": "h-4", "name": "Lyra", "species": "ELF", "heroClass": "RANGER", "level": 1 }
]
```

### Erreurs ajoutées

Aucune nouvelle : sans jeton valide, `401 NOT_AUTHENTICATED` (comme H1).

---

## H1 — Créer un héros

### Pourquoi cette story (Personne E)

| Lien avec ce que fait E | Détail |
|---|---|
| Niveau 1 et 0 point d'expérience au départ | C'est le point de départ de la progression (niveau, expérience) que E fait évoluer. |
| Équipement de départ équipé et dans l'inventaire | Même idée que l'inventaire de E ; en attendant le catalogue d'équipement (E1), l'équipement vient de l'enum `HeroClass`. |
| Le héros appartient à un joueur | La sélection d'un héros dans un lobby (L5) vérifie le propriétaire ; `Hero.ownerId` donne cette information. |

### Besoin

**En tant que** joueur, **je veux** créer un héros en choisissant son nom, son espèce, sa classe et ses six
caractéristiques, **afin de** le sélectionner dans un lobby et partir à l'aventure.

### Critères d'acceptation → tests

| Critère | Où | Test |
|---|---|---|
| Nom, espèce, classe et six caractéristiques obligatoires | `CreateHeroRequest` (`@NotNull`, `@Valid`) | `HeroResourceTest.createHero_withoutName_returns400`, `HeroResourceTest.createHero_withoutAbilities_returns400`, `HeroResourceTest.createHero_withoutOneAbilityScore_returns400` |
| Nom de 2 à 30 caractères (bornes 1/2 et 30/31) | `HeroName` | `HeroNameTest.name_belowMinimumLength_isRefused`, `HeroNameTest.name_atMinimumLength_isAccepted`, `HeroNameTest.name_aboveMaximumLength_isRefused`, `HeroNameTest.name_atMaximumLength_isAccepted` |
| Seulement des lettres et des espaces, pas d'espace au début ni à la fin | `HeroName` | `HeroNameTest.name_withDigitsOrSymbols_isRefused`, `HeroNameTest.name_withLeadingOrTrailingSpace_isRefused`, `HeroNameTest.name_blank_isRefused`, `HeroResourceTest.createHero_nameWithDigits_returns422` |
| Lettres accentuées acceptées | `HeroName` | `HeroNameTest.name_withAccentsAndInnerSpaces_isAccepted`, `HeroNameTest.name_withDecomposedAccent_equalsTheComposedName` |
| Nom unique dans tout le jeu, sans tenir compte des majuscules | `HeroName.isSameAs`, `InMemoryHeroRepository.save` | `HeroNameTest.isSameAs_differentCase_isTrue`, `InMemoryHeroRepositoryTest.save_nameUsedByAnotherPlayersHero_isRefused`, `InMemoryHeroRepositoryTest.save_sameNameInAnotherCase_isRefused`, `HeroResourceTest.createHero_nameTakenByAnotherPlayer_returns409`, `HeroResourceTest.createHero_nameTakenInAnotherCase_returns409` |
| Espèce Humain, Elfe, Nain ou Orc ; classe Guerrier ou Rôdeur | `Species.fromName`, `HeroClass.fromName` | `SpeciesTest.fromName_unknownName_isRefused`, `HeroClassTest.fromName_unknownName_isRefused`, `HeroResourceTest.createHero_unknownSpecies_returns400`, `HeroResourceTest.createHero_unknownClass_returns400` |
| Chaque caractéristique choisie de 3 à 18 (bornes 2/3 et 18/19) | `AbilityScores.chosen` | `AbilityScoresTest.chosen_belowMinimum_isRefused`, `AbilityScoresTest.chosen_atMinimum_isAccepted`, `AbilityScoresTest.chosen_aboveMaximum_isRefused`, `AbilityScoresTest.chosen_atMaximum_isAccepted`, `HeroResourceTest.createHero_chosenScoreBelowMinimum_returns422` |
| Bonus et pénalités de l'espèce ajoutés aux valeurs choisies | `Species.applyBonusesTo` | `SpeciesTest.human_addsOneToEveryAbility`, `SpeciesTest.elf_addsTwoDexterityAndOneIntelligence`, `SpeciesTest.dwarf_addsTwoConstitutionAndOneStrength`, `SpeciesTest.orc_addsTwoStrengthAndOneConstitutionAndRemovesOneIntelligence`, `HeroFactoryTest.create_dwarfWarrior_addsTheSpeciesBonusesToTheChosenAbilities` |
| Une caractéristique ne dépasse jamais 20 ; un Orc peut tomber à 2 en Intelligence | `AbilityScore.increasedBy` | `AbilityScoreTest.increasedBy_pastTheMaximum_isCappedAtTheMaximum`, `SpeciesTest.elf_withDexterityAtChosenMaximum_reachesTheCapOfTwenty`, `SpeciesTest.orc_withIntelligenceAtChosenMinimum_dropsBelowTheChosenMinimum`, `HeroResourceTest.createHero_orcWithIntelligenceAtChosenMinimum_endsWithTwo` |
| Modificateur = (valeur − 10) / 2 arrondi vers le bas (3 donne −4) | `AbilityScore.modifier` | `AbilityScoreTest.modifier_isHalfTheDistanceToTenRoundedDown`, `HeroResourceTest.createHero_validRequest_addsTheSpeciesBonusesAndShowsTheModifiers` |
| Niveau 1 et 0 point d'expérience | `HeroFactory` | `HeroFactoryTest.create_startsAtLevelOneWithoutExperience`, `LevelTest.first_isLevelOne`, `ExperienceTest.none_isZero` |
| Points de vie = base de la classe + modificateur de Constitution final, minimum 1 | `HitPoints.atFirstLevel` | `HitPointsTest.atFirstLevel_addsTheConstitutionModifierToTheBase`, `HitPointsTest.atFirstLevel_neverGoesBelowOne`, `HeroFactoryTest.create_warrior_hasTwelveBaseHitPointsPlusTheFinalConstitutionModifier`, `HeroFactoryTest.create_ranger_hasTenBaseHitPointsPlusTheFinalConstitutionModifier` |
| Le héros commence avec tous ses points de vie | `HitPoints.atFirstLevel` | `HitPointsTest.atFirstLevel_startsAtFullHealth`, `HeroResourceTest.createHero_validRequest_startsAtFullHitPoints` |
| Équipement initial de la classe, équipé et dans l'inventaire | `HeroClass`, `HeroFactory` | `HeroClassTest.warrior_startsWithALongswordAndChainMail`, `HeroClassTest.ranger_startsWithABowAndLeatherArmor`, `HeroFactoryTest.create_warrior_equipsALongswordAndChainMail`, `HeroFactoryTest.create_putsTheStarterEquipmentInTheInventory`, `HeroResourceTest.createHero_warrior_isEquippedAndHasTheStarterItemsInItsInventory`, `HeroResourceTest.createHero_ranger_receivesABowAndLeatherArmor` |
| Le héros appartient au joueur connecté ; autant de héros que voulu | `CreateHeroUseCase`, `Authentication` | `CreateHeroUseCaseTest.execute_validCommand_savesAHeroOwnedByTheCaller`, `HeroResourceTest.createHero_aPlayerCanCreateSeveralHeroes` |
| Identifiant unique attribué par le serveur | `HeroRepository.nextId`, `HeroFactory.create` | `InMemoryHeroRepositoryTest.nextId_firstCall_isTheFirstSequentialId`, `InMemoryHeroRepositoryTest.nextId_calledTwice_givesDifferentIds`, `InMemoryHeroRepositoryTest.nextId_whenTheSequentialIdIsAlreadyUsed_givesTheNextFreeOne`, `CreateHeroUseCaseTest.execute_validCommand_usesTheIdGivenByTheRepository`, `CreateHeroUseCaseTest.execute_twice_createsTwoHeroesWithTheSuccessiveIdsOfTheRepository`, `HeroFactoryTest.create_keepsTheGivenId` |
| Création refusée : message clair, aucun héros créé | `CreateHeroUseCase` | `CreateHeroUseCaseTest.execute_blankName_isRefusedAndNothingIsSaved`, `CreateHeroUseCaseTest.execute_invalidAbilityScore_isRefusedAndNothingIsSaved`, `HeroResourceTest.createHero_afterARefusedRequest_theNameIsStillFree` |
| Sans jeton valide : 401 | `Authentication`, `NotAuthenticatedException` | `InMemoryAuthenticationTest.identify_unknownToken_isRefused`, `InMemoryAuthenticationTest.identify_headerWithoutAValidBearerToken_isRefused`, `HeroResourceTest.createHero_withoutToken_returns401` |
| 201 avec `Location` et la fiche | `HeroResource.createHero` | `HeroResourceTest.createHero_validRequest_returns201WithLocation`, `HeroResourceTest.createHero_validRequest_locationPointsToTheCreatedHero`, `HeroResourceTest.createHero_validRequest_returnsTheSheetOfTheNewHero` |
| Le JSON de la story est accepté tel quel | `CreateHeroRequest` | `HeroResourceTest.createHero_acceptsTheDocumentedJson` |

### Route

`POST /heroes` — en-tête `Authorization: Bearer <jeton>`

Envoyé
```json
{
  "name": "Borin",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "abilities": {
    "strength": 15, "dexterity": 12, "constitution": 14,
    "intelligence": 8, "wisdom": 10, "charisma": 10
  }
}
```

Renvoyé — `201 Created`, en-tête `Location: /heroes/h-1` (l'identifiant est attribué par le serveur : `h-1`, `h-2`… en
sautant ceux déjà pris)
```json
{
  "id": "h-1", "playerId": "p-c204", "name": "Borin", "species": "DWARF", "heroClass": "WARRIOR",
  "level": 1, "experience": 0,
  "abilities": {
    "strength": { "score": 16, "modifier": 3 }, "dexterity": { "score": 12, "modifier": 1 },
    "constitution": { "score": 16, "modifier": 3 }, "intelligence": { "score": 8, "modifier": -1 },
    "wisdom": { "score": 10, "modifier": 0 }, "charisma": { "score": 10, "modifier": 0 }
  },
  "hitPoints": { "current": 15, "max": 15 },
  "weapon": { "id": "longsword", "name": "Épée longue" },
  "armor": { "id": "chain-mail", "name": "Armure de mailles" },
  "inventory": [ { "id": "longsword", "name": "Épée longue" }, { "id": "chain-mail", "name": "Armure de mailles" } ]
}
```

### Erreurs

Toujours `{ "error": "...", "description": "..." }`, jamais de trace de pile.

| Situation | Code | error | Exception |
|---|---|---|---|
| Champ absent, corps absent, JSON illisible | 400 | `INVALID_REQUEST` | Bean Validation (`@NotNull`, `@Valid`), `MalformedJsonExceptionMapper` |
| Espèce ou classe inconnue | 400 | `INVALID_REQUEST` | `UnknownOptionException` |
| Jeton absent ou inconnu | 401 | `NOT_AUTHENTICATED` | `NotAuthenticatedException` |
| Nom déjà utilisé (casse ignorée) | 409 | `HERO_NAME_TAKEN` | `HeroNameTakenException` |
| Nom invalide | 422 | `INVALID_HERO_NAME` | `InvalidHeroNameException` |
| Caractéristique choisie hors de 3 à 18 | 422 | `INVALID_ABILITY_SCORE` | `InvalidAbilityScoreException` |
| Autre règle du domaine brisée | 422 | `RULE_VIOLATED` | `DomainException` (valeur par défaut de `DomainExceptionMapper`) |
| Tout autre problème (bogue) | 500 | `INTERNAL_ERROR` | `UnexpectedExceptionMapper` (détail dans le journal du serveur seulement) |

Ordre des vérifications (le document ne le fixe pas, **à confirmer avec le client**) : corps invalide (400) → jeton (401)
→ espèce et classe (400) → nom (422) → caractéristiques (422) → unicité du nom (409).


## Architecture

```
epic/hero/
├─ api/            HeroResource (mince), CreateHeroRequest (DTO + Bean Validation), HeroResponse, HeroSummaryResponse,
│                  HeroMapper, DomainExceptionMapper, ValidationExceptionMapper,
│                  MalformedJsonExceptionMapper, UnexpectedExceptionMapper (filet 500), ApiError,
│                  UnprocessableStatus, ErrorResponse
├─ application/    CreateHeroUseCase, CreateHeroCommand, HeroOutput, ListHeroesUseCase, ListHeroesQuery, HeroSummaryOutput, GetHeroUseCase, GetHeroQuery,
│                  HeroOutputAssembler, Authentication (port), NotAuthenticatedException
├─ domain/         Hero (agrégat), HeroFactory, HeroName, AbilityScore, ChosenAbilities, Species, HeroClass, HitPoints,
│                  Level, Experience, Inventory, EquippedItems, HeroId/PlayerId (Value Objects), port HeroRepository,
│                  exceptions du domaine (une par règle, base DomainException)
├─ infrastructure/ InMemoryHeroRepository, InMemoryAuthentication, InMemoryStorage, DemoData
├─ installer/      HeroInstaller : seul endroit qui assemble les classes concrètes et les enregistre dans Jersey
└─ Main            démarre Grizzly sur http://localhost:8080/
src/test/java/epic/hero   tests (mvn test), fixtures et builders dans les sous-paquets fixtures ;
                          api/HeroResourceTest : vraies requêtes HTTP avec JerseyTest, JSON dans src/test/resources/json
```

Trajet de `POST /heroes` : JSON → `CreateHeroRequest` (DTO, validé) → `HeroMapper.toCommand` → `CreateHeroCommand` → `CreateHeroUseCase.execute`
(`HeroRepository.nextId`, `HeroFactory.create`, `HeroRepository.save`) → `HeroOutput` → `HeroMapper.toResponse` → `201 Created`.

`GET /heroes` : `ListHeroesUseCase.execute` → `HeroRepository.findAllOwnedBy` → `HeroOutputAssembler.summaryFrom` → `HeroSummaryResponse`.

`GET /heroes/{heroId}` : `GetHeroUseCase.execute` → `HeroRepository.get` (404) → `Hero.ensureOwnedBy` (403) → `HeroOutputAssembler.from` → `HeroResponse`.

**HTTP s'arrête à la couche api.** Le domaine lance `HeroNameTakenException` ; il ne sait pas ce qu'est un 409. C'est
`DomainExceptionMapper` (couche api) qui traduit chaque exception en statut et en code.

## Règles des séances appliquées

| Règle | Dans le code |
|---|---|
| Zéro commentaire (séance 2) | Aucun commentaire ; les noms portent l'intention (`HitPoints.atFirstLevel`, `HeroName.isSameAs`). |
| Pas de setters, comportements explicites (séance 1) | `Hero` est immuable ; aucun `setXxx`. |
| Objet valide dès sa création (séance 1) | `HeroName`, `AbilityScore`, `HitPoints`, `HeroId`, `PlayerId` refusent une valeur invalide dans leur constructeur. |
| Value Objects / Primitive Obsession | Identifiants typés au lieu de `String` ; `HeroName`, `Level`, `Experience`, `Inventory` sont des records immuables. |
| Factory | `HeroFactory.create` applique l'espèce, calcule les points de vie et donne l'équipement de la classe. |
| OCP | Une nouvelle espèce ou classe s'ajoute dans son enum (données, aucun `switch`). |
| Tell, Don't Ask | On demande au héros de vérifier son propriétaire (`hero.ensureOwnedBy(caller)`) au lieu de comparer des identifiants dans le cas d'utilisation. |
| Exceptions de domaine + exception mapper | Une exception par règle brisée ; aucun try/catch dans la ressource. |
| DIP / ports | Le domaine déclare `HeroRepository` ; `Authentication` est le port de l'application ; l'infrastructure les implémente et seul `HeroInstaller` instancie les classes concrètes. |
| Concurrence | Les méthodes de `InMemoryHeroRepository` sont synchronisées : l'unicité du nom est vérifiée dans `save`, de façon atomique. |
| REST | Nom pluriel `/heroes`, `201` avec `Location`, `@Consumes` et `@Produces` JSON, erreurs uniformes. |
| Tests (FIRST) | Un nouveau jeu d'objets par test, aucune horloge ni hasard, assertions Truth, ports simulés avec Mockito (jamais le domaine), noms `unité_condition_résultat`, bornes testées de chaque côté. |
| Git | Commits Conventional Commits, un commit par changement logique, PR de moins de 400 lignes (voir le guide de branches). |

## Décisions à confirmer avec le client

- **400 avant 401** : la validation du corps (Bean Validation) s'exécute avant le corps de la méthode ; une requête
  à la fois sans jeton et sans champ obligatoire reçoit donc 400 (même ordre que la story L5).
- **Espèce ou classe inconnue = 400**, comme l'indique la story, même si la règle est portée par le domaine : une
  valeur hors de la liste est une requête mal formée, pas une règle du jeu brisée.
- **Unicité du nom** : vérifiée dans `HeroRepository.save` pour rester atomique ; elle est écrite dans le contrat du
  port (`throws HeroNameTakenException`) et testée dans `InMemoryHeroRepositoryTest`.
- **Identifiants** : `h-1`, `h-2`… attribués par `HeroRepository.nextId` (même principe que `l-1` pour les lobbies), en
  sautant les identifiants déjà pris (`h-3`, `h-4`, `h-8`, `h-9` pour les héros de démonstration).
- **Pas de pagination sur `GET /heroes`** : le client attend un simple tableau et un joueur a peu de héros. Si la
  liste grossit, `limit` et `offset` s'ajouteront sans changer la forme des entrées.
- **403 ou 404 pour le héros d'un autre joueur** : la story demande 403. Cela confirme à un joueur qu'un identifiant
  existe ; répondre 404 dans les deux cas cacherait cette information.
- **Identifiant vide dans l'URL** : refusé par `HeroId` (400 `INVALID_REQUEST`), comme les identifiants de lobby.

## Intégration avec l'équipe

| Port | Fourni par | À l'intégration |
|---|---|---|
| `Authentication` | J2 (connexion) | Remplacer `InMemoryAuthentication` dans `HeroInstaller` par la vérification du vrai jeton ; il doit renvoyer un `PlayerId`. |
| `HeroRepository` | H1 à H3 | Même port pour les trois stories héros ; à brancher sur le stockage réel. |
| Équipement initial | E1 (catalogue d'équipement) | Remplacer les données de l'enum `HeroClass` par le catalogue. |
| `HeroInstaller`, `Main` | Toute l'équipe | `new HeroInstaller(storage).install(config)` comme `LobbyInstaller` ; les mappers génériques (`ValidationExceptionMapper`, `MalformedJsonExceptionMapper`, `UnexpectedExceptionMapper`, `ErrorResponse`) sont à mutualiser à la fusion. |

La story L5 (sélection d'un héros dans un lobby) peut réutiliser `HeroRepository.get` et `Hero.ensureOwnedBy` pour retrouver un héros et vérifier son propriétaire.

## Lancer

```bash
mvn test
```

```bash
mvn exec:java
```

Jetons de démonstration : `jeton-aria` (Thorin et Lyra), `jeton-bram` (Eldrin et Garrok), `jeton-cara` (aucun héros).

```bash
curl -i -X POST http://localhost:8080/heroes -H "Content-Type: application/json" -H "Authorization: Bearer jeton-cara" -d '{"name":"Borin","species":"DWARF","heroClass":"WARRIOR","abilities":{"strength":15,"dexterity":12,"constitution":14,"intelligence":8,"wisdom":10,"charisma":10}}'
```

```bash
curl -i http://localhost:8080/heroes -H "Authorization: Bearer jeton-aria"
```

```bash
curl -i http://localhost:8080/heroes/h-3 -H "Authorization: Bearer jeton-aria"
```

```bash
curl -i http://localhost:8080/heroes/h-8 -H "Authorization: Bearer jeton-aria"
```

Les requêtes avec le résultat attendu sont aussi dans `requests.http` (client HTTP d'IntelliJ ou extension « REST Client » de VS Code).

## Glossaire (langage ubiquitaire FR → code)

héros → `Hero` · espèce → `Species` · classe → `HeroClass` · caractéristique → `AbilityScore` · modificateur →
`AbilityScore.modifier` · points de vie → `HitPoints` · niveau → `Level` · expérience → `Experience` · inventaire →
`Inventory` · joueur → `PlayerId`.
Le code est en anglais parce que les routes, les champs JSON et les codes d'erreur validés par le client le sont.
