# Projet Epic — Domaine E (Inventaire, progression, journal) — Java 17 / Maven

Lancer : `mvn test` puis `mvn spring-boot:run` (API sur http://localhost:8080/api).

## Où mettre ça dans le repo
Copier `src/main/java/epic/domaineE/`, `src/main/java/epic/web/ControllerE.java`, `src/test/java/epic/*Test.java`.
`shared/`, `modele/`, `HerosMock`, `pom.xml`, `EpicApplication` = **étape 0, à fusionner avec l'équipe** (ne pas écraser le code des autres).
⚠ Le package racine est `epic` : change-le si votre repo en utilise un autre.

## Ce que E fournit aux autres
| Méthode | Utilisé par | Classe |
|---|---|---|
| `Journal.logEvenement(partieId, msg)` | B, C, D (à livrer EN PREMIER) | Journal |
| `Equipement.getArmeEquipee(h)`, `getCABase(h)` | C (attaque, CA) | Equipement |
| `Equipement.equiperArme(h, id)` | C (changement d'arme = action principale) | Equipement |
| `Potions.utiliserPotionSoin(h, id)` | C (potion = action principale) | Potions |
| `Progression.distribuerXP`, `Recompenses.recuperer` | B/C (fin de combat) | Progression / Recompenses |
| `Repos.effectuer(partie, groupe)` | endpoint | Repos |

## Endpoints (préfixe /api)
- GET    /heros/{id}/inventaire
- POST   /heros/{id}/inventaire            `{ "cle": "dague" }`
- DELETE /heros/{id}/inventaire/{objetId}
- POST   /heros/{id}/equiper/{objetId}
- POST   /heros/{id}/potions/{objetId}/utiliser
- GET    /parties/{id}/journal
- POST   /parties/{id}/repos
- POST   /parties/{id}/recompenses         `{ "rencontre": { "id", "nom", "xpTotal", "butin": ["potion_soin"] } }`

## ⚠ Hypothèses à vérifier avec le PDF
- `Catalogue.java` : armes/armures, dégâts, CA, restrictions par classe
- `ClasseHeros.java` : noms des 4 classes
- `Progression.java` : seuils XP (0/100/300/600/1000), PV gagnés par niveau
- `ReponseApi.java` : format JSON succès/erreur (§18)
- Objet équipé = reste dans l'inventaire (compte dans les 10)

## Remplacements de mocks (étape 3)
- `Contrats.getModificateur` → celui de A
- `Des` → module dés commun
- `Heros`, `Partie` → vraies classes de A et B (garder les mêmes getters)
- `DepotsMemoire` → dépôts réels (ConfigE.java)
- `HerosMock` → tests seulement
