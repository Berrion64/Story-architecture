# Projet Epic — Personne E : inventaire, progression, récompenses, repos, journal

Java 17 · Maven · **Jersey 3 (JAX-RS)** · serveur Grizzly · stockage en mémoire.

```bash
mvn test
```

```bash
mvn exec:java
```

L'API démarre sur `http://localhost:8080/api/` avec des **données de démonstration** (voir §4).

> Ce dépôt contient **seulement la partie E** et les mocks de l'étape 0 dont elle dépend (`Heros`, `Partie`,
> `infrastructure/DepotsMemoire`…). Ils se remplacent par le vrai code de A, B, C et D (voir §6).
>
> **Zéro commentaire dans le code** (séance 2 : « le code, c'est la documentation »). Les explications sont ici.

## 1. Architecture en couches (présentation « REST, HTTP et Jersey »)

```
epic/
├─ api/              HTTP seulement : ressources Jersey minces, DTO (+ Bean Validation), mappers, ExceptionMapper
│  ├─ inventaire/    InventaireResource, ObjetResponse, InventaireResponse, PotionResponse, InventaireMapper
│  ├─ journal/       JournalResource (paginé), PageEvenementsResponse, EvenementResponse, JournalMapper
│  ├─ repos/         ReposResource, EtatReposResponse
│  ├─ recompense/    RecompensesResource, AttribuerButinRequest, RecompensesResponse…, RecompensesMapper
│  └─ erreur/        ErreurJeuMapper, ValidationMapper, JsonInvalideMapper, ErreurInattendueMapper (filet 500), ErrorResponse
├─ application/      un use case par action + commandes + outputs (aucune dépendance à Jersey)
│  ├─ inventaire/    ConsulterInventaire, EquiperObjet, UtiliserPotion, JeterObjet, ActionsHorsCombat, CommandeObjet
│  ├─ journal/       ConsulterJournal, ConsulterJournalCommande
│  ├─ repos/         EffectuerRepos
│  └─ recompense/    RecupererRecompenses, ConsulterButin, AttribuerButin + commandes
├─ domain/           règles du jeu (aucune dépendance à Jersey ni à HTTP)
│  ├─ heros/         agrégat Héros : Heros, Inventaire, Arme, Armure, PotionSoin, Equipement, Potions,
│  │                 RestrictionsClasse, EquipementInitial, PointsDeVie, PointsDeMagie, NomHeros, Caracteristiques…
│  ├─ partie/        Partie, Rencontre, ports DepotParties et RencontresRemportees
│  ├─ progression/   ServiceProgression (service de domaine), TableNiveaux
│  ├─ recompense/    ButinEnAttente, EnregistrementRecompenses, port RegistreRecompenses
│  ├─ journal/       port Journal (logEvenement) ← livré EN PREMIER à B, C, D; Evenement, Pagination, Page
│  ├─ des/           port Des
│  └─ erreur/        ErreurJeu (abstraite), CodeErreur (sans HTTP), Exiger, exceptions communes
├─ infrastructure/   JournalMemoire, CatalogueMemoire, RegistreRecompensesMemoire, DesAleatoires,
│                    DepotsMemoire (MOCK de A, B, D), Stockage, DonneesDemo
├─ installer/        EpicInstaller : seul endroit qui connaît les classes concrètes et les enregistre dans Jersey
└─ Main              démarre Grizzly
```

Les dépendances vont **dans un seul sens** : `api → application → domain ← infrastructure`, et `installer` assemble tout.
Il n'y a aucun cycle entre les paquets du domaine.

Trajet d'une requête : JSON → DTO validé → `Mapper.versCommande` → commande → `UseCase.executer` (le domaine
travaille) → output → `Mapper.versReponse` → réponse HTTP.

**HTTP s'arrête à la couche api.** Le domaine lance `InventairePleinException`, qui porte le code métier
`INVENTAIRE_PLEIN`, mais il ne sait pas ce qu'est un 409. C'est `ErreurJeuMapper` qui choisit le statut.

## 2. Endpoints (préfixe `/api`)

| Méthode et URI | Réussite | Effet |
|---|---|---|
| `GET /heros/{herosId}/inventaire` | 200 | Objets, capacité (10), arme et armure équipées |
| `POST /heros/{herosId}/inventaire/{objetId}/equiper` | 200 | Équipe ou change l'arme ou l'armure (refusé en combat) |
| `POST /heros/{herosId}/inventaire/{objetId}/utiliser` | 200 | Boit une potion de soin (refusé en combat) |
| `DELETE /heros/{herosId}/inventaire/{objetId}` | 204 | Jette un objet (refusé en combat) |
| `GET /parties/{partieId}/journal?page=0&taille=20` | 200 | Journal paginé (taille de 1 à 100, 20 par défaut) |
| `POST /parties/{partieId}/repos` | 200 | Repos du groupe |
| `POST /parties/{partieId}/rencontres/{rencontreId}/recompenses` | 200 | XP et butin d'une rencontre remportée, une seule fois |
| `GET /parties/{partieId}/butin` | 200 | Butin en attente d'attribution |
| `POST /parties/{partieId}/butin/{butinId}/attribuer` `{ "herosId": "h-1" }` | 200 | Les joueurs donnent l'objet à un héros du groupe |

**Choix REST** (présentation « REST, HTTP et Jersey ») :
- Les URI sont des **noms au pluriel**; équiper, utiliser et attribuer sont des **actions métier** : un `POST` sur une
  sous-ressource nommée par l'action, comme `POST /reservations/7/cancel` (diapo 11). Jamais de
  `PATCH { "pvActuels": 20 }` : le client ne peut pas modifier l'état directement (§18 du projet).
- `DELETE` renvoie `204 No Content`. Une action qui renvoie un résultat renvoie `200`.
- Le journal grossit sans limite : il est **paginé** (`page`, `taille`, `totalElements`, `totalPages`) et la pagination
  descend jusqu'au port `Journal`.
- L'API est **sans état** : chaque requête contient tout ce qu'il faut.

Les réponses sont la représentation elle-même (aucune enveloppe). Les erreurs ont toujours la même forme, sans trace de pile :
```json
{ "error": "INVENTAIRE_PLEIN", "description": "Inventaire plein (maximum 10 objets)" }
```

| Statut | Quand | Codes `error` |
|---|---|---|
| 400 | Requête mal formée | `PARAMETRE_INVALIDE`, `TYPE_OBJET_INVALIDE`, `NOM_INVALIDE`, `CARACTERISTIQUE_INVALIDE` |
| 404 | Ressource introuvable | `HEROS_INTROUVABLE`, `PARTIE_INTROUVABLE`, `OBJET_INTROUVABLE`, `BUTIN_INTROUVABLE` |
| 409 | Interdit dans l'état actuel du jeu | `INVENTAIRE_PLEIN`, `ACTION_INTERDITE_EN_COMBAT`, `HEROS_HORS_COMBAT`, `PARTIE_TERMINEE`, `RENCONTRE_NON_REMPORTEE`, `RECOMPENSE_DEJA_RECUPEREE` |
| 422 | Bien formé mais contraire à une règle | `EQUIPEMENT_INCOMPATIBLE`, `MAGIE_INSUFFISANTE`, `HEROS_HORS_GROUPE` |
| 500 | Bogue (pas la faute du client) | `ERREUR_INTERNE` (le détail va seulement dans le journal du serveur) |

Les rejets de Jersey (route inconnue 404, méthode non permise 405…) gardent leur statut au lieu de devenir des 500.

## 3. Règles des séances appliquées

### Séance 1 (POO orientée domaine)

| Règle | Dans le code |
|---|---|
| Attributs privés, pas de setters | Aucun `setXxx` : l'état change par des comportements (`soigner`, `subirDegats`, `seReposer`, `monterDeNiveau`, `equiper`). |
| Langage ubiquitaire | « se reposer » = `seReposer`, « gagner un niveau » = `monterDeNiveau`, « équiper » = `equiper`. |
| Getters seulement si nécessaires | Les getters restants servent à l'affichage (§18) ou au combat (C); les collections retournées sont des copies non modifiables. |
| Objet valide dès sa création | `CreationHeros`, `Arme`, `Armure`, `PotionSoin`, `Rencontre`, `Partie`, `Evenement`, `ButinEnAttente`, `Pagination` refusent un état invalide. |
| Primitive Obsession → types | `NomHeros`, `Caracteristiques`, `PointsDeVie`, `PointsDeMagie`, `De`, `Pagination`. |
| Loi de Déméter, composition | On parle au `Heros`, jamais à son `Inventaire`; Guerrier, Rôdeur, Mage, Clerc sont des configurations, pas des sous-classes. |

### Séance 2 (Clean Code, SOLID, DDD)

| Concept | Dans le code |
|---|---|
| Zéro commentaire | Aucun commentaire; les noms portent l'intention. |
| Entités / Value Objects | Entités : `Heros`, `Partie`, `Inventaire`, chaque exemplaire d'`Objet`. Value Objects : `NomHeros`, `Caracteristiques`, `PointsDeVie`, `PointsDeMagie`, `De`, `Rencontre`, `Evenement`, `Pagination`… |
| Invariants | PV et magie → `PointsDeVie`, `PointsDeMagie`; 10 objets, posséder avant d'équiper → `Inventaire`; récompense unique → `RegistreRecompenses`. |
| Agrégat | `domain/heros` = l'agrégat Héros (héros, inventaire, armes, armures, potions), comme la diapo 87. `Partie` est un autre agrégat qui référence les héros par identifiant. |
| Exceptions de domaine + exception mapper | Une classe par règle brisée; `ErreurJeuMapper` traduit; aucun try/catch dans les ressources. |
| SRP | Un use case = une action; ressources minces; le domaine ne connaît ni HTTP ni Jersey. |
| OCP / pas de switch | `Equipable.equiperSur(inventaire)`; armes, armures et restrictions sont des données. |
| DIP / ports | Les use cases dépendent de `Journal`, `Des`, `CatalogueObjets`, `RegistreRecompenses`, `DepotHeros`, `DepotParties`, `RencontresRemportees`. |
| Factory / Parameter Object | `CatalogueMemoire`, `EquipementInitial`; `CreationHeros`, les commandes. |
| Concurrence | `Inventaire` et `RegistreRecompensesMemoire` vérifient et modifient en un seul appel synchronisé (`ConcurrenceTest`). |

## 4. Essayer l'API

Données de démonstration (`DonneesDemo`) : héros `h-1` Thorin (Guerrier, blessé, avec une potion), `h-2` Eldrin (Mage),
`h-3` Mira (Clerc, dans aucune partie); partie `p-1` avec Thorin et Eldrin; rencontres remportées `r-1`
« Patrouille gobeline » (150 XP, potion et dague) et `r-2` « Antre du Troll » (300 XP, armure de cuir).
Les identifiants des objets sont générés : on les lit dans l'inventaire.

```bash
curl -i http://localhost:8080/api/heros/h-1/inventaire
```

```bash
curl -i -X POST http://localhost:8080/api/heros/h-1/inventaire/<objetId>/utiliser
```

```bash
curl -i -X POST http://localhost:8080/api/parties/p-1/rencontres/r-2/recompenses
```

```bash
curl -i http://localhost:8080/api/parties/p-1/butin
```

```bash
curl -i -X POST http://localhost:8080/api/parties/p-1/butin/<butinId>/attribuer -H "Content-Type: application/json" -d '{"herosId":"h-2"}'
```

```bash
curl -i -X POST http://localhost:8080/api/parties/p-1/repos
```

```bash
curl -i "http://localhost:8080/api/parties/p-1/journal?page=0&taille=5"
```

## 5. Ce que E fournit aux autres

| Quoi | Utilisé par | Détail |
|---|---|---|
| `Journal.logEvenement(partieId, message)` | **B, C, D (en premier)** | Port injecté par le constructeur; en test : `new JournalMemoire(Clock.systemUTC())`. |
| `Equipement.equiperArme(heros, objetId)` | C | Action « changer d'arme » (en combat, c'est C qui consomme l'action principale). |
| `Equipement.getArmeEquipee(h)`, `Equipement.getCABase(h)` | C | Dés de l'arme et CA de l'équipement (10+DEX, cuir 11+DEX, mailles 16). |
| `Potions.utiliserPotionSoin(heros, objetId)` | C | 2d4+2, plafonné, la potion disparaît. |
| `EquipementInitial.attribuer(heros)` | **A** | À appeler à la création du héros. |

## 6. Intégration avec A, B, C, D

1. **A (héros)** : fournir `Heros` (racine d'agrégat sans setters, construit par `new Heros(CreationHeros)`) et implémenter `DepotHeros`; appeler `EquipementInitial.attribuer`.
2. **B (parties)** : `Partie` avec `getGroupe`, `contientHeros`, `demarrerCombat`, `terminerCombat`, `terminer`, `estEnCombat`, `estTerminee`; implémenter `DepotParties`.
3. **D (rencontres)** : implémenter `RencontresRemportees.trouver(partieId, rencontreId)`.
4. **C (combat)** : utiliser `Equipement`, `Potions` et `Journal`.
5. Retirer `DepotsMemoire` et `DonneesDemo`, puis brancher les vrais dépôts dans `EpicInstaller`.
6. Il ne doit y avoir **qu'un seul** `Main` et un seul serveur Jersey dans le projet commun.

## 7. Conformité au PDF

| § | Règle | Où | Test |
|---|---|---|---|
| 7 | Inventaire : 10 objets max, chaque exemplaire compte, refus si plein | `Inventaire` | `InventaireTest` |
| 7 | Armes (6) et armures (3) avec les valeurs du PDF | `CatalogueMemoire.parDefaut` | `EquipementTest`, `EquipementInitialTest` |
| 5 | Restrictions d'équipement par classe | `RestrictionsClasse.parDefaut` | `EquipementTest` (4 classes × 8 équipements) |
| 5 | Équipement initial par classe | `EquipementInitial` | `EquipementInitialTest` |
| 7 | Une arme et une armure à la fois; posséder l'objet avant de l'équiper | `Inventaire`, `Equipement` | `InventaireTest`, `HerosTest` |
| 7 | CA : 10+DEX / cuir 11+DEX / mailles 16 | `Heros.classeArmureBase`, `Armure.calculerCA` | `EquipementTest` |
| 7 | Potion 2d4+2, plafonnée aux PV max, disparaît | `Potions` | `PotionsTest` (dés imposés) |
| 3 | Nom : 2 à 30 lettres ou espaces (exemples du PDF) | `NomHeros` | `NomHerosTest` |
| 3 | Six caractéristiques, jamais plus de 20, modificateur arrondi vers le bas | `Caracteristiques` | `CaracteristiquesTest` |
| 6 | PV jamais négatifs ni au-dessus du max; un héros à 0 PV peut être soigné | `PointsDeVie` | `PointsDeVieTest`, `HerosTest` |
| 6 | Magie jamais négative ni au-dessus du max | `PointsDeMagie` | `PointsDeMagieTest` |
| 7 | Changer d'arme ou boire une potion : action principale en combat | refusé par l'API en combat (`ActionsHorsCombat`) | `CasInventaireTest`, `EndpointsTest` |
| 15 | XP divisée également, partie entière seulement | `ServiceProgression.distribuerXp` | `ServiceProgressionTest` (100/3 = 33) |
| 15 | Niveaux 1 à 5 : 0 / 300 / 900 / 2700 / 6500 | `TableNiveaux` | `TableNiveauxTest` |
| 15 | PV max : PV de base / 2 + mod. CON, minimum 1 | `ClasseHeros.gainPvMaxParNiveau` | `ServiceProgressionTest`, `HerosTest` |
| 15 | Butin : les **joueurs** l'attribuent aux héros du groupe | `AttribuerButin` | `AttribuerButinTest` |
| 15 | Récompenses une seule fois par rencontre | `EnregistrementRecompenses`, `RegistreRecompensesMemoire` | `RecupererRecompensesTest`, `ConcurrenceTest` |
| 15 | Repos : PV et magie, retire les effets, interdit en combat | `EffectuerRepos`, `Heros.seReposer` | `EffectuerReposTest` |
| 16 | Journal lisible, chronologique, par partie | `JournalMemoire` | `JournalMemoireTest` |
| 17 | Stockage en mémoire | `infrastructure/*Memoire` | — |
| 18 | Erreurs claires, sans détails internes | `ErreurJeuMapper`, `ErreurInattendueMapper` | `ErreurJeuMapperTest`, `EndpointsTest` |
| 18 | Endpoints : inventaire, équipement, potion, journal, repos, récompenses, butin | `api/*Resource` | `EndpointsTest` (HTTP réel, `JerseyTest`) |
| 13 | Résultats de dés vérifiables automatiquement | port `Des` + `DesFixes` en test | `PotionsTest` |

## 8. Interprétations à confirmer avec le client (§1 : « poser des questions »)

Le PDF ne tranche pas ces cas. Voici ce que le code fait **par défaut** (un changement = une ligne ou un test à ajuster).

1. **Guerrier et Bâton** : « armes de mêlée » inclut masse, dague **et bâton** → le Guerrier peut utiliser le Bâton. « Épées » du Rôdeur = Épée longue.
2. **Potion à 0 PV** : refusée (un héros hors combat ne peut effectuer aucune action, §6). Il se soigne par un sort de Clerc ou un repos.
3. **Changer d'armure en combat** : le PDF ne parle que de l'arme; l'API refuse tout changement d'équipement pendant un combat.
4. **Jeter un objet** : le PDF n'en parle pas; permis hors combat (sinon un inventaire plein bloquerait le butin).
5. **Gain de niveau** : seuls les PV **max** augmentent (pas les PV actuels), pour qu'un héros à 0 PV ne soit pas ressuscité par un niveau.
6. **XP** : tous les héros du groupe en reçoivent une part égale, même ceux à 0 PV (ils ont participé).
7. **« Récupérer les récompenses »** est une action explicite du client (XP distribuée à ce moment-là, une fois par rencontre).
8. **Contenu du butin** par rencontre : non défini dans le PDF. E n'invente aucune table : le butin vient de `Rencontre.butin` fourni par D.
9. **Repos** refusé si la partie est terminée (sinon il ressusciterait un groupe entièrement vaincu).
10. **Bonus de maîtrise** : seul le niveau 1 (+2) est défini. À préciser pour les niveaux 2 à 5 (C en a besoin).

## 9. Limites connues
- Tout est en mémoire (voulu, §17). Les règles de E (capacité, récompense unique, butin unique) résistent aux requêtes
  simultanées; les PV et l'XP du `Heros` appartiennent au mock de A.
- Pas encore d'authentification : le document « Stories — Joueur et Lobby » exige `Authorization: Bearer <jeton>` sur
  toutes les routes. Elle viendra avec J2 (connexion) et la propriété des héros (A).
