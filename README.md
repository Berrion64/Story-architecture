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
| E | En attente d'intégration |

## 6. Stories

| Story | Description | État |
|---|---|---|
| J1 | Créer un joueur | Présente dans A |
| J2 | Authentification | Présente dans A |
| J3 | Consulter son profil | Présente dans A |
| H1 | Créer un héros | Présente dans A |
| H2 | Lister ses héros | Présente dans A |
| H3 | Consulter un héros | Présente dans A |
| E1 | Catalogue des équipements | Intégrée et testée |
| E2 | Détail d'un équipement | En attente d'intégration |
| P1 | Lancer une partie | En attente d'intégration |
| P2 | Consulter une partie | En attente d'intégration |
| P3 | Minimum de deux joueurs | En attente d'intégration |

Les autres stories seront ajoutées après vérification des fonctionnalités déjà présentes dans les parties du projet final.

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

## 8. Module Équipement

Le catalogue des équipements contient les armes, les armures et les potions.

La story E1 permet de consulter le catalogue.

| Méthode | Route | Description |
|---|---|---|
| GET | `/equipment` | Consulter le catalogue |

Le catalogue des équipements est accessible aux joueurs authentifiés par un jeton Bearer. Les requêtes sans jeton ou avec un jeton invalide sont refusées.

## 9. Module Combat

- Calcul de l'ordre d'initiative.
- Gestion des tours et des rounds.
- Attaques physiques et coups critiques.
- Actions de défense.
- Gestion des dégâts et des points de vie.
- Gestion des participants hors combat.
- Détermination de l'équipe gagnante.
- Limitation à une action principale par tour.
- Connexion au modèle de héros du module A.

## 10. Module Bestiaire, Rencontres et Magie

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

## 11. Démarrage de l'application

1. Ouvrir le projet dans IntelliJ IDEA.
2. Configurer le JDK 21.
3. Charger les dépendances Maven.
4. Exécuter la classe `epic.Main`.

Adresse du serveur : `http://localhost:8080`

## 12. Tests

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
- La progression des héros.
- Les opérations d'inventaire.
- Le journal des événements.

Le nombre total de tests sera actualisé après chaque intégration.

## 13. Gestion des branches

| Branche | Responsabilité |
|---|---|
| main | Version finale stable |
| dev | Intégration des fonctionnalités |
| feature/* | Développement des fonctionnalités et stories |
| backup/* | Sauvegarde avant intégration |

Les parties du projet final sont intégrées progressivement dans dev.

La branche main reçoit uniquement la version validée du projet.

Les commits suivent la convention Conventional Commits.

## 14. Historique des branches de la personne A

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

## 15. Travaux d'intégration restants

- Intégrer la partie E.
- Harmoniser les réponses d'erreur HTTP.
- Unifier le catalogue des équipements et l'inventaire.
- Harmoniser les règles d'équipement des héros.
- Finaliser la gestion de la progression.
- Finaliser le journal des événements.
- Connecter les combats aux groupes et aux parties.
- Exposer les fonctionnalités métier par les routes REST.
- Restructurer les packages selon l'architecture de Restalo.
- Intégrer les stories restantes.
- Valider l'ensemble des tests.
- Fusionner dev vers main.

