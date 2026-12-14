# Epic API RPG — fusion H7, H8 et H9

Projet Maven Java 17 réunissant les fonctionnalités des trois modules de l’archive :

- **H7** : équiper une arme ou une armure (`PUT /heroes/{heroId}/weapon`, `PUT /heroes/{heroId}/armor`).
- **H8** : retirer l’arme ou l’armure sans la supprimer de l’inventaire (`DELETE /heroes/{heroId}/weapon`, `DELETE /heroes/{heroId}/armor`).
- **H9** : attaquer un héros de la même partie (`POST /heroes/{heroId}/attacks`).

Les ressources H7/H8 sont maintenant enregistrées dans `EpicInstaller` en plus de la ressource H9. Les méthodes de déséquipement nécessaires à H8 ont été ajoutées à `Heros` et `Inventaire`.

## Lancer

```bash
mvn clean test
mvn exec:java
```

Serveur : `http://localhost:8080/api/`.

## Requêtes HTTP

Voir `requests/H7-H8-equipement.http` et `requests/H9-attaque.http`. Les notes et l’ordre d’exécution sont dans `requests/README-TESTS-HTTP.md`.

## Limites connues

Le module source ne contient pas le module d’authentification/Joueur mentionné par les stories. Le contrôle `Authorization: Bearer` n’est donc pas implémenté ici. Les données de démonstration et plusieurs routes historiques restent en français (`/heros/...`) ; les nouvelles routes H7/H8/H9 suivent les chemins anglais demandés dans les stories.
