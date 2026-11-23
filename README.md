# Projet Epic — Personne E : inventaire, progression, récompenses, repos, journal

Java 17 / Maven / Spring Boot. Lancer : `mvn test` puis `mvn spring-boot:run` (API sur `http://localhost:8080/api`).

> Ce dépôt ne contient **que la partie E** + les mocks de l'étape 0 (héros, partie, dépôts) dont elle dépend.
> Les mocks sont marqués « MOCK » dans leur Javadoc et se remplacent par le vrai code de A, B, C, D (voir §4).

## 1. Organisation du code

```
epic/
├─ journal/        Journal (interface), JournalMemoire, Evenement, ServiceJournal      ← livré EN PREMIER
├─ inventaire/     CatalogueObjets/CatalogueMemoire, RestrictionsClasse, Equipement,
│                  Potions, EquipementInitial, ServiceInventaire (+ vues JSON)
├─ progression/    TableNiveaux, ServiceProgression
├─ recompenses/    ServiceRecompenses, ServiceButin, RegistreRecompenses
├─ repos/          ServiceRepos
├─ modele/         Heros, Partie… (mocks étape 0) + Objet, Arme, Armure, PotionSoin, Inventaire (à E)
├─ ports/          DepotHeros, DepotParties, RencontresRemportees   ← ce que E exige des autres
├─ mock/           DepotsMemoire                                    ← MOCK : remplace les dépôts de A, B, D
├─ shared/         Des (interface) + DesAleatoires, CodeErreur, ErreurJeu, ReponseApi, Contrats
└─ web/            4 contrôleurs fins, GestionErreurs, ConfigDomaine, ConfigMocks
```

Choix de conception (pour l'oral : « pourquoi ? »)

| Choix | Raison |
|---|---|
| `Inventaire` est une **entité** qui refuse le 11e objet | Personne ne peut contourner le max de 10 en modifiant une liste (§7). |
| `Objet` = interface; `Arme`, `Armure`, `PotionSoin` = types distincts | Plus de record à 9 champs dont la plupart valaient `null`. |
| Restrictions par classe = **données** (`RestrictionsClasse`) sur des `CategorieEquipement` | Ajouter une classe ou une arme = 1 ligne, sans toucher à la logique (§19). |
| Catalogue en mémoire derrière l'interface `CatalogueObjets` | Même idée que le bestiaire (§17) : la source des données peut changer. |
| `Journal` et `Des` = **interfaces injectées** | Plus d'état statique global; les tests imposent des jets de dés (§13). |
| Services courts, un cas d'utilisation chacun, dépendances par constructeur | Pas de « god class » : plus longue méthode = 10 lignes, plus grosse classe = 91 lignes. |
| Le domaine n'a aucune annotation Spring; `ConfigDomaine` assemble tout | Domaine testable sans serveur. |
| `CodeErreur` porte son statut HTTP | Plus de « 404/409/400/500 » écrits en dur, même dans `GestionErreurs`. |
| « Vérifier puis modifier » en un seul appel synchronisé (`Inventaire`, `RegistreRecompenses`) | Deux requêtes simultanées ne peuvent ni dépasser 10 objets, ni récupérer deux fois une rencontre, ni attribuer deux fois un butin (`ConcurrenceTest`). |

## 2. Ce que E fournit aux autres

| Quoi | Utilisé par | Détail |
|---|---|---|
| `Journal.logEvenement(partieId, message)` | **B, C, D (en premier)** | Recevoir un `Journal` par le constructeur. Dans les tests : `new JournalMemoire(Clock.systemUTC())`. |
| `Equipement.equiperArme(heros, objetId)` | C | Action « changer d'arme » (consomme l'action principale **en combat** : c'est C qui décide). |
| `Equipement.getArmeEquipee(h)` → `Optional<Arme>` | C | `Arme.degats()` (dés), `Arme.caracteristique()`. |
| `Equipement.getCABase(h)` | C | CA de l'équipement **avec** le modificateur de Dextérité (10+DEX, cuir 11+DEX, mailles 16). C ajoute les bonus temporaires. |
| `Potions.utiliserPotionSoin(heros, objetId)` | C | 2d4+2, plafonné, la potion disparaît. C vérifie que c'est le bon tour/l'action principale. |
| `EquipementInitial.attribuer(heros)` | **A** | À appeler à la création du héros (équipement initial du §5, déjà équipé). |
| `ServiceRecompenses.recuperer(partieId, rencontreId)` | endpoint | XP + butin d'une rencontre remportée, une seule fois. |
| `ServiceRepos.effectuer(partieId)` | endpoint | Repos du groupe. |

**Changements par rapport aux mocks de l'étape 0 (à fusionner avec l'équipe)**
- `Heros.getInventaire()` retourne un `Inventaire` (remplace la `List<Objet>` + `armeEquipeeId` + `armureEquipeeId`).
  Ajout de `Heros.getModificateur(Caracteristique)`.
- `ClasseHeros` aligné sur le PDF : `GUERRIER, RODEUR, MAGE, CLERC` (+ `getPvBase()` du tableau du §5).
- `Objet` n'est plus un record unique : voir `Arme`, `Armure`, `PotionSoin` (accesseurs `degats()`, `caracteristique()`, `calculerCA()`).
- `Des` et `Journal` sont des interfaces (même signature de méthode : `roll(nb, faces, bonus)` / `logEvenement(partieId, message)`).
- `ErreurJeu(code, message)` : le statut HTTP vient de `CodeErreur` (plus de 3e argument).
- `Partie` expose `estEnCombat()` et `estTerminee()`; la liste des récompenses récupérées est maintenant dans `RegistreRecompenses`.

## 3. Endpoints (préfixe `/api`)

| Méthode et URI | Effet |
|---|---|
| `GET  /heros/{id}/inventaire` | Objets, capacité (10), arme et armure équipées |
| `POST /heros/{id}/equiper/{objetId}` | Équipe/change l'arme ou l'armure (refusé pendant un combat) |
| `POST /heros/{id}/potions/{objetId}/utiliser` | Boit une potion de soin (refusé pendant un combat) |
| `DELETE /heros/{id}/inventaire/{objetId}` | Jette un objet (refusé pendant un combat) |
| `GET  /parties/{id}/journal` | Journal des événements |
| `POST /parties/{id}/repos` | Repos du groupe |
| `POST /parties/{id}/rencontres/{rencontreId}/recompenses` | Récupère XP + butin (une fois par rencontre) |
| `GET  /parties/{id}/butin` | Butin en attente d'attribution |
| `POST /parties/{id}/butin/{butinId}/attribuer` `{ "herosId": "…" }` | Les joueurs donnent l'objet à un héros du groupe |

Réponses : `{ "succes": true, "donnees": … }` ou `{ "succes": false, "erreur": { "code": "INVENTAIRE_PLEIN", "message": "…" } }`.
Statuts : 400 requête invalide · 404 introuvable · 409 interdit dans l'état actuel du jeu · 422 règle du jeu.

**Endpoints retirés (ils permettaient de tricher, contre §1 et §18)** : `POST /heros/{id}/inventaire {cle}` (ajout libre d'objets) et
`POST /parties/{id}/recompenses {rencontre:{xpTotal, butin}}` (le client fournissait lui-même l'XP et le butin).

## 4. Intégration avec A, B, C, D

1. **A (héros)** : fournir `Heros` avec `getInventaire()`, `getModificateur(…)`; appeler `EquipementInitial.attribuer(heros)` à la création; implémenter `DepotHeros`.
2. **B (parties)** : `Partie.getGroupe()`, `estEnCombat()`, `estTerminee()`; implémenter `DepotParties` (dont `trouverPartieDuHeros`).
3. **D (rencontres)** : implémenter `RencontresRemportees.trouver(partieId, rencontreId)` → `Rencontre(id, nom, xpTotal, butin)`; `xpTotal` = somme de l'XP des créatures (Gobelin 50, Orc 100, Troll 300).
4. **C (combat)** : appeler `Equipement`, `Potions`, `Journal` comme au §2.
5. Supprimer `mock/DepotsMemoire` et `web/ConfigMocks`; garder `web/ConfigDomaine`.

## 5. Conformité au PDF

| § | Règle | Où | Test |
|---|---|---|---|
| 7 | Inventaire : 10 objets max, chaque exemplaire compte, refus si plein | `modele.Inventaire` | `InventaireTest` |
| 7 | Armes (6) et armures (3) avec les valeurs du PDF | `CatalogueMemoire.parDefaut` | `EquipementTest`, `EquipementInitialTest` |
| 5 | Restrictions d'équipement par classe | `RestrictionsClasse.parDefaut` | `EquipementTest` (4 classes × 8 équipements) |
| 5 | Équipement initial par classe | `EquipementInitial` | `EquipementInitialTest` |
| 7 | Une arme et une armure à la fois; posséder l'objet avant de l'équiper | `Inventaire`, `Equipement` | `InventaireTest`, `EquipementTest` |
| 7 | CA : 10+DEX / cuir 11+DEX / mailles 16 | `Equipement.getCABase`, `Armure.calculerCA` | `EquipementTest` |
| 7 | Potion 2d4+2, plafonnée aux PV max, disparaît | `Potions` | `PotionsTest` (dés imposés) |
| 7 | Changer d'arme / potion : action principale en combat | refusé par l'API en combat (`ServiceInventaire`); C gère l'action | `ServiceInventaireTest` |
| 15 | XP divisée également, partie entière seulement | `ServiceProgression.distribuerXp` | `ServiceProgressionTest` (100/3 = 33) |
| 15 | Niveaux 1 à 5 : 0 / 300 / 900 / 2700 / 6500 | `TableNiveaux` | `TableNiveauxTest` (bornes) |
| 15 | PV max : PV de base / 2 + mod. CON, minimum 1 | `ServiceProgression` | `ServiceProgressionTest` |
| 15 | Butin : les **joueurs** l'attribuent aux héros du groupe | `ServiceButin` | `ServiceButinTest` |
| 15 | Repos : PV + magie, retire les effets, interdit en combat | `ServiceRepos` | `ServiceReposTest` |
| 16 | Journal lisible, chronologique, par partie | `JournalMemoire` | `JournalMemoireTest` |
| 17 | Stockage en mémoire | `JournalMemoire`, `RegistreRecompenses` | — |
| 18 | Erreurs claires, sans détails internes | `CodeErreur`, `GestionErreurs` | `GestionErreursTest`, `EndpointsTest` |
| 18 | Endpoints : inventaire, équipement, potion, journal, repos, récompenses, butin | `web/*Controller` | `EndpointsTest` (HTTP réel, MockMvc) |
| 1, 8 | Le serveur reste la source de vérité même avec des requêtes simultanées | `Inventaire`, `RegistreRecompenses` | `ConcurrenceTest` |
| 13 | Résultats de dés vérifiables automatiquement | `Des` (interface) + `DesFixes` en test | `PotionsTest` |

## 6. Interprétations à confirmer avec le client (§1 : « poser des questions »)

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

## 7. Limites connues
- Tout est en mémoire (voulu, §17). Les règles de E (capacité, récompense unique, butin unique) sont protégées contre les
  requêtes simultanées; les champs du `Heros` (PV, XP) appartiennent au mock de A et ne sont pas synchronisés.
- `Heros.getModificateur` (mock de A) suppose que les six caractéristiques sont renseignées.
