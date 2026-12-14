# Tests HTTP H7, H8 et H9

Les fichiers `.http` permettent de tester l'API directement dans VS Code avec l'extension **REST Client**.

## 1. Installation

1. Ouvrir VS Code.
2. Aller dans Extensions.
3. Rechercher **REST Client**.
4. Installer l'extension publiée par Huachao Mao.

## 2. Démarrer l'API

À la racine du projet, ouvrir un terminal et exécuter :

```bash
mvn clean test
mvn exec:java
```
Ou aller sur Main.java et et lancer Run Java (extensions Java à installer)

L'API est accessible à :

`http://localhost:8080/api/`

Garder le serveur ouvert pendant les tests.

## 3. Exécuter les tests

1. Ouvrir le dossier `requests`.
2. Ouvrir `H7-H8-equipement.http` ou `H9-attaque.http`.
3. Cliquer sur **Send Request** au-dessus de la requête.
4. Consulter la réponse dans VS Code.

## 4. Données de démonstration

- `h-1` : Thorin, Guerrier.
- `h-2` : Eldrin, Mage.

Pour H7, exécuter d'abord le GET de l'inventaire et copier l'identifiant réel de l'objet avant de faire le PUT.

Pour H9, les dés sont aléatoires : une attaque peut toucher ou rater.

## 5. Note

L'authentification avec `Authorization: Bearer` n'est pas intégrée dans ce module.

La route historique de l'inventaire utilise `/heros/{herosId}/inventaire`, tandis que les routes H7, H8 et H9 utilisent `/heroes/{heroId}`.
