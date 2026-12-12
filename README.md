# API RPG — Stories

## Description

Projet réalisé dans le cadre du cours 420-310-MV — Architecture de logiciel.

L'objectif est de développer et de tester les fonctionnalités d'une API REST pour un jeu de rôle.

## Technologies utilisées

- Java 21
- Maven
- Jersey
- Grizzly
- JUnit 5
- Truth
- Mockito
- Git et GitHub

## Architecture

Le projet respecte les principes de Clean Architecture, Domain-Driven Design (DDD) et Clean Code.

Les fonctionnalités sont organisées en quatre couches :

- `domain` : objets et règles du domaine.
- `application` : cas d'utilisation.
- `infrastructure` : implémentation des repositories.
- `api` : ressources REST et transformation des réponses.

## Stories

| Story | Description | État |
|---|---|---|
| E1 | Catalogue des équipements | Implémentée, authentification en attente |
| E2 | Détail d'un équipement | À réaliser |
| P1 | Lancer une partie | À réaliser |
| P2 | Consulter une partie | À réaliser |
| P3 | Minimum 2 joueurs | À réaliser |

## Démarrage de l'application

1. Ouvrir le projet dans IntelliJ IDEA.
2. Configurer le JDK 21.
3. Charger les dépendances Maven.
4. Exécuter la classe `epic.Main`.

Adresse du serveur : `http://localhost:8080`

## Routes API disponibles

| Méthode | Route | Description |
|---|---|---|
| GET | `/equipment` | Consulter le catalogue des équipements |

## Tests

Les tests sont exécutés avec Maven.

Dans IntelliJ, utiliser Maven → Lifecycle → clean, puis test.

La story E1 comprend 56 tests automatisés couvrant le domaine, l'infrastructure, l'application et l'API REST.

## Limitation actuelle

L'authentification J2 n'est pas disponible. La protection des routes par un jeton Bearer reste à intégrer.

## Gestion des branches

- `main` : version stable.
- `dev` : intégration des fonctionnalités.
- `feature/*` : développement des stories.

Les modifications sont intégrées dans `dev` à l'aide de Pull Requests.