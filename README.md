# Epic RPG — Projet final et Stories

## 1. Description

Projet réalisé dans le cadre du cours 420-310-MV — Architecture de logiciel.

L'objectif est de développer une API REST pour un jeu de rôle permettant de gérer les joueurs, les héros, les groupes, les combats, les équipements, les rencontres et la progression.

## 2. Technologies utilisées

- Java 21
- Maven
- Jersey 3.1.5
- Grizzly HTTP
- HK2
- JSON-B
- Jakarta Bean Validation
- Password4j 1.8.2
- JUnit 5
- Truth
- Mockito
- ArchUnit
- Git et GitHub

## 3. Architecture

Le projet s'inspire de l'architecture de Restalo et respecte les principes suivants :

- Clean Architecture
- Domain-Driven Design (DDD)
- Screaming Architecture
- SOLID
- Clean Code
- Injection de dépendances

Les responsabilités sont réparties en quatre couches :

| Couche | Responsabilité |
|---|---|
| api | Ressources REST, requêtes, réponses et gestion des erreurs |
| application | Cas d'utilisation et orchestration |
| domain | Entités, objets-valeurs et règles métier |
| infrastructure | Persistance et implémentations techniques |

La restructuration définitive par fonctionnalité métier sera effectuée après l'intégration des différentes parties.

## 4. Répartition du projet final

| Personne | Responsabilités |
|---|---|
| A | Joueurs, héros et caractéristiques |
| B | Gestion des groupes |
| C | Moteur de combat |
| D | Bestiaire, rencontres, magie et effets temporaires |
| E | Inventaire, progression et journal des événements |

## 5. État de l'intégration

| Partie | État |
|---|---|
| A | Intégrée et testée |
| B | Intégrée et testée |
| C | Intégrée et testée |
| D | Intégrée et testée |
| E | Intégrée en entier : un seul héros, celui de A (à valider avec `mvn clean test`) |

## 6. Stories

| Story | Description | Route | État |
|---|---|---|---|
| J1 | Créer un joueur | `POST /players` | Intégrée (personne A), section 6.2 |
| J2 | Authentification | `POST /sessions` | Intégrée (personne A), section 6.2 |
| J3 | Consulter son profil | `GET /players/{playerId}` | Intégrée (personne A), section 6.2 |
| H1 | Créer un héros | `POST /heroes` | Intégrée (personne E), section 6.1 |
| H2 | Lister ses héros | `GET /heroes` | Intégrée (personne E), section 6.1 |
| H3 | Consulter la fiche d'un héros | `GET /heroes/{heroId}` | Intégrée (personne E), section 6.1 |
| H4 | Gain d'expérience et montée de niveau | Domaine / `AwardEliminationExperience` | Intégrée (personne A), section 6.2 |
| L1 à L4 | Créer, consulter, rejoindre et quitter un lobby | `/lobbies...` | Présentes (B) |
| L5 | Sélectionner un héros | `PUT /lobbies/{lobbyId}/players/{playerId}/hero` | Intégrée (personne E), section 6.1 |
| L6 | Lancer la partie | `POST /lobbies/{lobbyId}/game` | Intégrée (personne E), section 6.1 |
| E1 | Catalogue des équipements | `GET /equipment` | Intégrée et testée |
| E2 | Détail d'un équipement | `GET /equipment/{equipmentId}` | Implémentée et testée |
| P1 | Lancer une partie | `POST /lobbies/{lobbyId}/game?mode=FREE_FOR_ALL` | Implémentée et testée |
| P2 | Consulter une partie | `GET /games/{gameId}` | Implémentée et testée |
| P3 | Minimum de deux joueurs | `POST /lobbies/{lobbyId}/game?mode=FREE_FOR_ALL` | Implémentée et testée |Les autres stories seront ajoutées après vérification des fonctionnalités déjà présentes dans les parties du projet final.

### 6.1 Stories de la personne E intégrées

| Story | Ce qui est dans `dev` | Origine |
|---|---|---|
| H1 | Route `POST /heroes` ajoutée (`MyHeroesResource`). Elle utilise le héros, le dépôt et la création de A : un héros créé ici est donc sélectionnable dans un lobby. | Branche `feature/h1-create-hero` |
| H2 | Route `GET /heroes` : héros du joueur connecté seulement, du plus ancien au plus récent, liste vide sans erreur. | Branche `feature/h2-list-heroes` |
| H3 | Route `GET /heroes/{heroId}` (cas d'utilisation `GetHeroSheet`) : fiche complète, `403 FORBIDDEN` pour le héros d'un autre joueur, `404 HERO_NOT_FOUND` pour un héros inexistant. | Branche `feature/h3-get-hero` |
| L5 | Déjà dans `dev` : le lobby (`SelectHeroUseCase`, `Lobby.selectHero`) reprend le code de la branche `story/l5` avec des ajouts de B (états, verrou). Les 29 tests de `story/l5` existent dans `dev`. | Branche `story/l5` |
| L6 | Déjà dans `dev`, sous une forme adaptée : `StartGameUseCase` valide le lancement dans le lobby, puis `GameCreatorAdapter` crée une `Partie` du module partie/combat au lieu de l'agrégat `Game` de la branche `story/l6`. Trois tests de `story/l6` ont été ajoutés (`StartGameGuaranteesTest`). | Branche `story/l6` |

Choix à confirmer avec l'équipe :

- Les anciennes routes de A (`/players/{playerId}/heroes`) sont conservées. Les deux jeux de routes utilisent les mêmes cas d'utilisation et le même dépôt.
- Les classes MAGE et CLERIC restent acceptées, car le projet final contient la magie. Les stories H1 à H3 ne listent que WARRIOR et RANGER.
- L6 permet de lancer une partie coopérative de 1 à 4 joueurs.
- P1 permet de lancer une partie chacun pour soi avec le paramètre `mode=FREE_FOR_ALL`.
- Le mode coopératif reste le mode par défaut.
- P3 imposera un minimum de deux joueurs pour le mode chacun pour soi, sans modifier les règles du mode coopératif.

### 6.2 Stories de la personne A intégrées

| Story | Ce qui est dans `dev` | Origine |
|---|---|---|
| J1 | Route `POST /players` (`PlayerResource`, `CreatePlayer`) : création d'un compte joueur avec validation du pseudonyme (`Pseudonym`), du courriel (`Email`), mot de passe d'au moins 8 caractères (`RawPassword`, `422 PASSWORD_TOO_SHORT`), hachage Argon2id (`Argon2PasswordHasher`) et unicité pseudonyme/courriel (`409 PSEUDONYM_TAKEN`, `409 EMAIL_TAKEN`). | Branche `feature/story-j1-account` |
| J2 | Route `POST /sessions` (`SessionResource`, `Login`) : authentification par courriel et mot de passe, génération d'un jeton JWT HS256 (`HmacJwtTokenService`), filtre d'authentification Bearer (`AuthenticationFilter`, `BearerTokenAuthenticator`) et rejet des identifiants invalides (`401 INVALID_CREDENTIALS`). | Branche `feature/story-j2-login` |
| J3 | Route `GET /players/{playerId}` (`PlayerResource`, `GetPlayerProfile`) : consultation de son propre profil avec jeton Bearer, `401 NOT_AUTHENTICATED` si non authentifié, `403 FORBIDDEN` pour le profil d'un autre joueur, `404 PLAYER_NOT_FOUND` si inexistant, et protection des routes de héros par propriétaire. | Branche `feature/story-j3-profile` |
| H4 | Progression d'expérience (`ExperienceProgression`, `Hero.awardEliminationExperience`, `AwardEliminationExperience`, `HeroRepository.save`, `HitPoints.increaseBy`) : attribution de 300 XP par élimination, seuils des niveaux 1 à 5 (`300`, `900`, `2 700`, `6 500`), gain de PV (`baseHitPoints / 2 + mod CON`, min `1`), plafonnement au niveau 5 avec cumul d'XP et conservation des règles d'intégration (`gainLevels`, `LevelGain`, héros à 0 PV). | Branche `feature/story-h4-experience` |

### 6.3 Stories H7 et H8 intégrées 

| Story | Routes | Comportement intégré |
|---|---|---|
| H7 | `PUT /heroes/{heroId}/weapon` et `PUT /heroes/{heroId}/armor` | Équipe une arme ou une armure déjà présente dans l'inventaire. Le héros doit être vivant. L'action reste possible pendant une partie, conformément au cas d'utilisation H7. |
| H8 | `DELETE /heroes/{heroId}/weapon` et `DELETE /heroes/{heroId}/armor` | Retire l'équipement actif sans supprimer l'objet de l'inventaire. Le héros doit être vivant. |

Les quatre routes sont enregistrées par `EpicInstaller.installerInventaire`. Elles utilisent le dépôt de héros principal (`HeroRepository`), le dépôt des parties et le journal déjà utilisés par le projet. Les ressources vérifient aussi que le jeton Bearer appartient au propriétaire du héros, via `AutorisationInventaire`.

### 6.4 H9 — attaque d'un héros allié

| Route | Comportement intégré |
|---|---|
| `POST /heroes/{heroId}/attacks` | Le héros identifié dans l'URL doit être le héros actif du tour. Il peut attaquer un autre héros vivant qui participe au même combat. |

La ressource `AttaqueResource` est enregistrée par `EpicInstaller.installerRencontres`. Elle utilise le même `ModifierCombat` que les actions ordinaires et vérifie l'authentification, l'appartenance à la partie et le tour actif. Le moteur expose une méthode dédiée à H9 pour autoriser cette attaque alliée; la règle générale des attaques `ATTAQUER` reste inchangée et continue de refuser les cibles de la même équipe.

En cas d'élimination de la cible, le héros attaquant reçoit les 300 XP d'élimination prévus par le modèle et une potion de soin si son inventaire n'est pas plein. La victoire globale du combat continue toutefois de suivre les règles du combat actuel (héros contre créatures) : éliminer un héros allié ne termine pas à elle seule la partie.

Exemple de requête : `requests/H9-attaque.http`. L'endpoint exige un jeton Bearer valide.

**Validation :** Java 21 est présent. Maven et `mvnw` ne sont pas disponibles dans l'environnement de préparation. Les classes métier modifiées (`SystemeAttaque`, `Combat`, `ModifierCombat`) ont été compilées avec `javac` contre les classes déjà compilées du projet. Les tests Maven complets et l'intégration Jersey restent à exécuter localement avec `mvn clean test`.

## 7. Module Joueurs et Héros

### Joueurs

- Identification des joueurs.
- Inscription et authentification.
- Hachage des mots de passe.
- Gestion des jetons d'authentification.
- Consultation du profil.
- Persistance en mémoire.

### Héros

- Création et identification des héros.
- Validation et unicité des noms.
- Gestion des caractéristiques et des modificateurs.
- Gestion des espèces et des classes.
- Gestion des points de vie et de magie.
- Attribution de l'équipement initial.
- Consultation des héros.

### Espèces

| Espèce | Modificateurs |
|---|---|
| HUMAN | +1 à toutes les caractéristiques |
| ELF | +2 DEX, +1 INT |
| DWARF | +2 CON, +1 STR |
| ORC | +2 STR, +1 CON, -1 INT |

### Classes

| Classe | PV de base | PM initiaux | Arme initiale | Armure initiale |
|---|---:|---:|---|---|
| WARRIOR | 12 | 0 | longsword | chain-mail |
| RANGER | 10 | 0 | bow | leather-armor |
| MAGE | 6 | 10 | staff | Aucune |
| CLERIC | 10 | 8 | mace | chain-mail |

Les valeurs et règles métier seront validées lors de l'intégration complète.

### Routes des héros conformes aux stories H1 à H3

Toutes les routes demandent un jeton Bearer.

| Situation | Statut | `error` |
|---|---|---|
| Jeton absent ou invalide | 401 | `NOT_AUTHENTICATED` |
| Champ absent, espèce ou classe inconnue | 400 | `INVALID_REQUEST` |
| Nom déjà utilisé (majuscules ignorées, tous joueurs) | 409 | `HERO_NAME_TAKEN` |
| Nom invalide (2 à 30 lettres ou espaces, sans espace au début ni à la fin) | 422 | `INVALID_HERO_NAME` |
| Caractéristique choisie hors de 3 à 18 | 422 | `INVALID_ABILITY_SCORE` |
| Héros d'un autre joueur | 403 | `FORBIDDEN` |
| Héros inexistant | 404 | `HERO_NOT_FOUND` |

Corps de `POST /heroes` : `name`, `species`, `heroClass` et `abilities` (`strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma`). La fiche renvoyée contient les caractéristiques avec leur score et leur modificateur, les points de vie et de magie, l'arme et l'armure équipées (ou `null`) et l'inventaire.

Les erreurs 422 s'appliquent aussi à l'ancienne route `POST /players/{playerId}/heroes`.

### Progression des héros

- Seuils d'expérience : 300 (niveau 2), 900, 2 700 et 6 500 (niveau 5).
- À chaque niveau, les PV maximum et actuels augmentent du même montant : PV de base / 2 + modificateur de Constitution, avec un minimum de 1. Un Guerrier avec 16 en Constitution gagne 9 PV. Cette règle remplace un ancien calcul de `Hero` qui ajoutait 1 PV de trop.
- Un héros à 0 PV qui gagne un niveau voit ses PV maximum augmenter, mais il reste à 0 PV : monter de niveau ne le relève pas.
- L'expérience continue de s'accumuler au niveau 5.

## 8. Module Équipement

Le catalogue des équipements contient les armes, les armures et les potions.

Les stories E1 et E2 permettent de consulter le catalogue et les propriétés d'un équipement précis.

| Méthode | Route | Description | Statut HTTP |
|---|---|---|---|
| GET | `/equipment` | Consulter le catalogue | 200 |
| GET | `/equipment/{equipmentId}` | Consulter un équipement | 200, 404 |

### Consulter le catalogue

```http
GET /equipment
Authorization: Bearer <token>
```

### Consulter un équipement

```http
GET /equipment/longsword
Authorization: Bearer <token>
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

Les routes utilisent l'authentification Bearer de la story J2. Les requêtes sans jeton ou avec un jeton invalide doivent retourner une réponse HTTP 401 `NOT_AUTHENTICATED`.

### Tests

- Recherche d'un équipement par identifiant.
- Consultation d'un équipement existant.
- Consultation d'un équipement inexistant.
- Validation des réponses HTTP 200 et 404.
- Conservation du fonctionnement du catalogue E1.
- Validation de l'authentification Bearer après intégration.
## 9. Module Inventaire, repos, progression, récompenses et journal (personne E)

Ces fonctionnalités utilisent uniquement le héros du module A (`epic.domain.hero.entity.Hero`) et son dépôt (`HeroRepository`). L'ancien héros de test de E (`Heros`, `DepotHeros`, ses objets-valeurs de PV, de magie, de nom et de caractéristiques, `TableNiveaux` et les données de démo) a été retiré : le projet n'a plus qu'un seul agrégat de héros et un seul inventaire (`Inventaire`). `DepotsMemoire` reste, car il garde les parties et les rencontres remportées. Toutes les routes demandent un jeton Bearer. Pour l'inventaire, le joueur doit posséder le héros. Pour les routes de partie, il doit posséder un héros du groupe (sinon `403 FORBIDDEN`).

| Méthode et route | Réussite | Effet |
|---|---|---|
| `GET /heros/{herosId}/inventaire` | 200 | Objets, capacité (10), arme et armure équipées |
| `POST /heros/{herosId}/inventaire/{objetId}/equiper` | 200 | Équipe une arme ou une armure (refusé en combat) |
| `POST /heros/{herosId}/inventaire/{objetId}/utiliser` | 200 | Boit une potion de soin (refusé en combat) |
| `DELETE /heros/{herosId}/inventaire/{objetId}` | 204 | Jette un objet (refusé en combat) |
| `POST /parties/{partieId}/repos` | 200 | Repos du groupe, interdit en combat |
| `POST /parties/{partieId}/rencontres/{rencontreId}/recompenses` | 200 | Expérience et butin d'une rencontre remportée, une seule fois |
| `GET /parties/{partieId}/butin` | 200 | Butin en attente d'attribution |
| `POST /parties/{partieId}/butin/{butinId}/attribuer` | 200 | Les joueurs donnent l'objet à un héros du groupe |
| `GET /parties/{partieId}/journal?page=0&taille=20` | 200 | Journal paginé (taille de 1 à 100) |

Fonctionnement des récompenses :

- Une rencontre est remportée quand le combat de la partie est terminé et que l'équipe des héros a gagné (`RencontresRemporteesParCombat`). La victoire est mémorisée avant le démarrage de la rencontre suivante.
- L'expérience est la somme de l'expérience des créatures vaincues, partagée également entre les héros du groupe (100 pour 3 héros : 33 chacun, le reste est perdu).
- Le butin vient de `TableRecompenses` : patrouille gobeline (potion de soin, dague), campement orc (hache), antre du troll (armure de cuir). Les joueurs l'attribuent ensuite aux héros du groupe.
- Les récompenses d'une rencontre ne peuvent être récupérées qu'une fois (`409 RECOMPENSE_DEJA_RECUPEREE`).
- Chaque étape est écrite dans le journal de la partie.

Les routes des récompenses et du journal exigent un jeton Bearer et l'appartenance à la partie : aucun constructeur sans autorisation n'existe plus.

Codes d'erreur propres à E : `HEROS_INTROUVABLE`, `PARTIE_INTROUVABLE`, `OBJET_INTROUVABLE`, `BUTIN_INTROUVABLE` (404), `INVENTAIRE_PLEIN`, `ACTION_INTERDITE_EN_COMBAT`, `PARTIE_TERMINEE`, `RENCONTRE_NON_REMPORTEE`, `RECOMPENSE_DEJA_RECUPEREE` (409), `EQUIPEMENT_INCOMPATIBLE`, `HEROS_HORS_GROUPE` (422).

## 10. Module Combat

- Calcul de l'ordre d'initiative.
- Gestion des tours et des rounds.
- Attaques physiques et coups critiques.
- Actions de défense.
- Gestion des dégâts et des points de vie.
- Gestion des participants hors combat.
- Détermination de l'équipe gagnante.
- Limitation à une action principale par tour.
- Connexion au modèle de héros du module A.

## 11. Module Bestiaire, Rencontres et Magie

### Bestiaire

- Gobelin.
- Orc.
- Troll.
- Comportements de sélection des cibles.
- Caractéristiques et attaques propres aux créatures.

### Rencontres

- Patrouille de gobelins.
- Campement d'orcs.
- Antre du troll.
- Gestion des rencontres remportées.

### Magie

- Projectile magique.
- Boule de feu.
- Soin.
- Bénédiction.
- Gestion des points de magie.

### Effets temporaires

- Empoisonnement.
- Étourdissement.
- Renforcement de la défense.

Ces fonctionnalités sont intégrées au domaine métier.
Leur exposition complète par les routes REST reste à finaliser.

## 12. Démarrage de l'application

1. Ouvrir le projet dans IntelliJ IDEA.
2. Configurer le JDK 21.
3. Charger les dépendances Maven.
4. Exécuter la classe `epic.Main`.

Adresse du serveur : `http://localhost:8080`

## 13. Tests

Les tests sont exécutés avec Maven.

Dans IntelliJ IDEA :

1. Ouvrir le panneau Maven.
2. Sélectionner Lifecycle.
3. Exécuter clean.
4. Exécuter test.

Commande équivalente :

```bash
mvn clean test
```

Les tests couvrent notamment :

- Les règles métier.
- Les objets-valeurs.
- Les entités.
- Les repositories.
- Les cas d'utilisation.
- Les ressources REST.
- L'authentification.
- Le catalogue des équipements.
- Le moteur de combat.
- L'ordre d'initiative.
- Les attaques et les défenses.
- Les tours et les rounds.
- Le bestiaire et les rencontres.
- Les sorts et les effets temporaires.
- L'évolution des points de vie et de magie.
- La progression des héros (PV gagnés par niveau, expérience au niveau 5).
- Les opérations d'inventaire, d'équipement et de potions sur le héros de A (`CasInventaireTest`, `EquipementTest`, `EquipementInitialTest`, `PotionsTest`).
- Le repos du groupe, les accès simultanés et la progression du groupe (`EffectuerReposTest`, `ConcurrenceTest`, `ServiceProgressionTest`).
- Les récompenses, le butin et leur attribution aux héros de A.
- La détection d'une rencontre remportée à partir du combat.
- Le journal des événements.
- Les routes `/heroes` des stories H1 à H3.
- Les garanties du lancement de partie (L6).

Le nombre total de tests sera actualisé après chaque intégration.

## 14. Gestion des branches

| Branche | Responsabilité |
|---|---|
| main | Version finale stable |
| dev | Intégration des fonctionnalités |
| feature/* | Développement des fonctionnalités et stories |
| backup/* | Sauvegarde avant intégration |

Les parties du projet final sont intégrées progressivement dans dev.

La branche main reçoit uniquement la version validée du projet.

Les commits suivent la convention Conventional Commits.

## 15. Historique des branches de la personne A

- feature/player-entity
- feature/player-repository
- feature/hero-identity
- feature/hero-abilities
- feature/hero-modifiers
- feature/hero-species
- feature/hero-classes
- feature/hero-resources
- feature/hero-creation
- feature/hero-repository
- feature/hero-consultation
- feature/player-hero-api

Ces branches ont été regroupées dans AyoubMerged.

## 16. Travaux d'intégration restants

- Harmoniser les réponses d'erreur HTTP entre les modules. Dans l'application assemblée, les erreurs de validation (pagination du journal, corps absent) et les JSON mal formés sont traités par les convertisseurs d'erreurs globaux du lobby (`INVALID_REQUEST`). Les convertisseurs de E (`PARAMETRE_INVALIDE`) ne servent que lorsque `EpicInstaller.installer` est utilisé seul, par exemple dans les tests.
- Fusionner les deux tables de règles d'équipement : `RestrictionsClasse` (E) et `HeroClass.allowsEquipment` (A) donnent les mêmes résultats sur les huit équipements du catalogue et sont toutes deux appliquées.
- Unifier les routes de E (`/parties/{partieId}/...`, `/heros/{herosId}/...`) avec celles des stories (`/games/{gameId}`, `/heroes/{heroId}`).
- Retirer les anciennes routes `/players/{playerId}/heroes` quand l'équipe aura confirmé les routes des stories.
- Exposer les actions de combat par des routes REST : sans elles, une rencontre ne peut pas être remportée par l'API.
- Intégrer les stories restantes : P3.
- Connecter la consultation et les actions de combat du mode chacun pour soi.
- Valider la synchronisation des points de vie et de la progression des héros entre les modules.
- Restructurer les packages selon l'architecture de Restalo.
- Valider l'ensemble des tests avec `mvn clean test`.
- Fusionner dev vers main.
