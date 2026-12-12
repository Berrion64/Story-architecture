## P3 — Minimum de deux joueurs

### Changement demandé par le client

Une partie doit maintenant contenir entre deux et quatre joueurs.

### Route REST

POST /lobbies/{lobbyId}/game

La route de lancement reste inchangée.

### Fonctionnalités

- Refus du lancement lorsque l'hôte est seul.
- Validation du nombre de participants dans le domaine.
- Validation du nombre de joueurs avant la création de la partie.
- Aucun verrouillage du lobby après un refus.
- Aucun enregistrement de partie après un refus.
- Possibilité de relancer la partie après l'arrivée d'un deuxième joueur.
- Conservation des autres règles de lancement.

### Réponses HTTP

| Statut | Code | Description |
|--------|------|-------------|
| 201 | - | Partie créée |
| 401 | NOT_AUTHENTICATED | Joueur non authentifié |
| 403 | NOT_HOST | Joueur non hôte |
| 404 | LOBBY_NOT_FOUND | Lobby inexistant |
| 409 | NOT_ENOUGH_PLAYERS | Nombre insuffisant de joueurs |
| 409 | PLAYERS_NOT_READY | Héros non sélectionné |
| 409 | GAME_ALREADY_STARTED | Partie déjà lancée |

### Exemple de réponse d'erreur

```json
{
    "error": "NOT_ENOUGH_PLAYERS",
    "description": "At least two players are required to start a game"
}
```

### Architecture

- Domain : Game et NotEnoughPlayersException.
- Application : validation dans StartGameUseCase.
- API : NotEnoughPlayersExceptionMapper.

### Tests

- GameTest : 2 nouveaux tests.
- StartGameUseCaseTest : 5 nouveaux tests.
- GameResourceTest : 1 nouveau test.

Total P3 : 8 nouveaux tests.

### Intégration restante

- Enregistrement du nouveau ExceptionMapper.
- Intégration avec le véritable module Lobby.
- Vérification de l'arrivée d'un deuxième joueur après un refus.
- Vérification de l'authentification J2.
- Harmonisation de la route de lancement avec L6.