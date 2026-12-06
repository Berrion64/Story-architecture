# Epic RPG — Module Joueur & Héros (`AyoubMerged`)

Implémentation du module **Joueurs & Héros** (**Person A**, branches 01 à 12) selon une architecture en couches inspirée de **Clean Architecture** et **Domain-Driven Design (DDD)**.

- **Langage / Build** : Java 21, Maven (`epic:epic-person-a:1.0.0`)
- **API REST** : Jersey 3.1.5 (`jakarta.ws.rs`, Grizzly HTTP, HK2, JSON-B)
- **Tests** : JUnit 5.10.2 (`24` tests sur `14` classes de test)

---

## 1. Architecture et Arborescence

Les dépendances pointent vers le domaine : `api` et `infrastructure` dépendent des couches internes, tandis que `domain` ne dépend d'aucun framework.

```text
projet-epic/
├── pom.xml
└── src/
    ├── main/java/epic/
    │   ├── api/                                  # Adaptateur HTTP REST (Jersey 3)
    │   │   ├── error/PlayerHeroErrorMappers.java
    │   │   ├── hero/   (resource, mapper, request, response)
    │   │   └── player/ (resource, mapper, request, response)
    │   ├── application/                          # Cas d'utilisation (Use Cases)
    │   │   ├── hero/
    │   │   │   ├── consultation/details/GetHero.java
    │   │   │   ├── consultation/list/ListHeroes.java
    │   │   │   └── creation/ (CreateHero.java, CreateHeroCommand.java)
    │   │   └── player/creation/CreatePlayer.java
    │   ├── domain/                               # Règles métier en Java pur
    │   │   ├── hero/
    │   │   │   ├── ability/     (Ability, AbilityScore, BaseAbilities, Abilities)
    │   │   │   ├── creation/    (HeroFactory, InitialEquipment)
    │   │   │   ├── entity/      (Hero)
    │   │   │   ├── heroClass/   (HeroClass, ClassRestrictions)
    │   │   │   ├── identity/    (HeroId, HeroName)
    │   │   │   ├── repository/  (HeroRepository, DuplicateHeroNameException)
    │   │   │   ├── resource/    (HitPoints, MagicPoints)
    │   │   │   └── species/     (Species)
    │   │   └── player/
    │   │       ├── entity/      (Player)
    │   │       ├── identity/    (PlayerId, PlayerName)
    │   │       └── repository/  (PlayerRepository)
    │   ├── infrastructure/persistence/memory/    # Dépôts en mémoire
    │   │   ├── hero/InMemoryHeroRepository.java
    │   │   └── player/InMemoryPlayerRepository.java
    │   └── installer/
    │       └── PlayerHeroInstaller.java          # Enregistrement Jersey du module
    └── test/java/epic/                           # Tests unitaires & d'intégration en mémoire
```

---

## 2. Règles métier implémentées

### Joueur (`epic.domain.player`)
- **`Player`** : identifié par un `PlayerId` (`UUID`) et un `PlayerName` non vide / non blanc.
- **`PlayerRepository`** : port de persistance (`save`, `findById`) implémenté en mémoire par `InMemoryPlayerRepository` (`ConcurrentHashMap`).

### Héros (`epic.domain.hero`)
- **`HeroName`** : 2 à 30 lettres ou espaces (sans espaces en début/fin) ; clé d'unicité insensible à la casse (`uniquenessKey()`).
- **Caractéristiques** :
  - `Ability` : `STRENGTH`, `DEXTERITY`, `CONSTITUTION`, `INTELLIGENCE`, `WISDOM`, `CHARISMA`.
  - `BaseAbilities` : scores de base entre `3` et `18`, stockés dans une `Map<Ability, Integer>` immuable (sans `switch/case`).
  - `AbilityScore` : score final entre `2` et `20`, modificateur calculé par `Math.floorDiv(value - 10, 2)`.
- **Espèces (`Species`)** :
  - `HUMAN` : `+1` à toutes les caractéristiques
  - `ELF` : `+2 DEX`, `+1 INT`
  - `DWARF` : `+2 CON`, `+1 STR`
  - `ORC` : `+2 STR`, `+1 CON`, `-1 INT`
  - Scores plafonnés à `20` après bonus.
- **Classes (`HeroClass`) et restrictions (`ClassRestrictions`)** :
  - `WARRIOR` (`12` PV base, `0` PM, arme `longsword`, armure `chain-mail`)
  - `RANGER` (`10` PV base, `0` PM, arme `bow`, armure `leather-armor`)
  - `MAGE` (`6` PV base, `10` PM, arme `staff`, sans armure)
  - `CLERIC` (`10` PV base, `8` PM, arme `mace`, armure `chain-mail`)
- **Ressources et création** :
  - `HitPoints.full(base, constitutionModifier)` : `max = Math.max(1, base + modificateur CON)`.
  - `MagicPoints.full(initialMagic)`.
  - `HeroFactory` crée le héros au niveau `1` avec `0` XP et son `InitialEquipment`.

---

## 3. API REST (`epic.api` & `PlayerHeroInstaller`)

Le module s'enregistre dans une `ResourceConfig` Jersey 3 via :
```java
new PlayerHeroInstaller().register(resourceConfig, playerRepository, heroRepository);
```

### Endpoints exposés
| Méthode | Route | Description | Réponse |
|---|---|---|---|
| `POST` | `/players` | Crée un joueur (`{ "name": "Arthur" }`) | `201 Created` + en-tête `Location` + `PlayerResponse` |
| `POST` | `/players/{playerId}/heroes` | Crée un héros pour le joueur | `201 Created` + en-tête `Location` + `HeroResponse` |
| `GET` | `/players/{playerId}/heroes` | Liste les héros d'un joueur | `200 OK` + `List<HeroResponse>` |
| `GET` | `/players/{playerId}/heroes/{heroId}` | Consulte le détail d'un héros du joueur | `200 OK` + `HeroResponse` |

### Gestion des erreurs (`PlayerHeroErrorMappers`)
| Exception | Statut HTTP | Code JSON (`error`) |
|---|---|---|
| `IllegalArgumentException` | `400 Bad Request` | `INVALID_REQUEST` |
| `NoSuchElementException` | `404 Not Found` | `NOT_FOUND` |
| `DuplicateHeroNameException` | `409 Conflict` | `HERO_NAME_TAKEN` |

---

## 4. Lancer les tests

**Prérequis** : JDK 21 et Maven.

```bash
mvn clean test
```

Résultat attendu : **24 tests exécutés, 0 échec, 0 erreur**, avec trace console étape par étape pour chaque test (`[NomTest] 1. ... -> OK: ...`).

---

## 5. Historique des 12 branches intégrées

Chaque fonctionnalité a été intégrée étape par étape dans `AyoubMerged` via sa branche dédiée :

1. `feature/player-entity` — Entité `Player`, `PlayerId`, `PlayerName`
2. `feature/player-repository` — `PlayerRepository`, `InMemoryPlayerRepository`, `CreatePlayer`
3. `feature/hero-identity` — `HeroId`, `HeroName`
4. `feature/hero-abilities` — `Ability`, `BaseAbilities`
5. `feature/hero-modifiers` — `AbilityScore`, `Abilities`
6. `feature/hero-species` — `Species` et modificateurs raciaux
7. `feature/hero-classes` — `HeroClass` et `ClassRestrictions`
8. `feature/hero-resources` — `HitPoints`, `MagicPoints`
9. `feature/hero-creation` — `Hero`, `InitialEquipment`, `HeroFactory`
10. `feature/hero-repository` — `HeroRepository`, `InMemoryHeroRepository`, `CreateHero`, `CreateHeroCommand`, `DuplicateHeroNameException`
11. `feature/hero-consultation` — `GetHero`, `ListHeroes`
12. `feature/player-hero-api` — Ressources REST, DTO, mappers, `PlayerHeroErrorMappers`, `PlayerHeroInstaller`

---

## 6. Points d'intégration à harmoniser (`TODO`)

Des commentaires `TODO` dans le code identifient les points à raccorder avec le reste de l'application (`B`, `C`, `D`, `E`) :
- **`PlayerHeroInstaller`** : enregistrer l'installateur depuis `EpicInstaller` avec les dépôts partagés.
- **`PlayerHeroErrorMappers`** : réutiliser les mappers d'erreurs communs pour éviter les doublons.
- **`PlayerRepository` / `HeroRepository`** : partager les instances de dépôts entre les modules (lobby, combat, progression).
- **`Hero` / `HitPoints` / `MagicPoints`** : connecter les PV, PM, niveau et XP à l'état évolutif de combat et de progression, et unifier avec l'agrégat `Heros`.
- **`HeroFactory` / `ClassRestrictions`** : résoudre les IDs d'équipement initial et les catégories d'armes/armures avec le catalogue et l'inventaire partagés.
