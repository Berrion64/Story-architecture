## P2 — Consulter une partie

### Route REST

GET /games/{gameId}

### Fonctionnalités

- Consultation d'une partie par ses participants.
- Consultation autorisée pendant et après la partie.
- Consultation autorisée aux participants éliminés.
- Affichage du mode et de l'état de la partie.
- Affichage des informations publiques des héros.
- Affichage des points de vie actuels et maximum.
- Détection automatique de la fin de partie.
- Identification du dernier héros debout comme gagnant.
- Restauration des points de vie de tous les participants.
- Interdiction d'appliquer des dégâts après la fin de partie.

### Réponses HTTP

| Statut | Code | Description |
|--------|------|-------------|
| 200 | - | Consultation réussie |
| 401 | NOT_AUTHENTICATED | Joueur non authentifié |
| 403 | FORBIDDEN | Joueur non participant |
| 404 | GAME_NOT_FOUND | Partie inexistante |

### Exemple de réponse

```json
{
    "id": "g-1",
    "lobbyId": "l-1",
    "mode": "FREE_FOR_ALL",
    "state": "FINISHED",
    "winnerHeroId": "h-1",
    "heroes": [
        {
            "id": "h-1",
            "name": "Thorin",
            "playerId": "p-1",
            "level": 2,
            "hitPoints": {
                "current": 24,
                "max": 24
            }
        },
        {
            "id": "h-2",
            "name": "Eldrin",
            "playerId": "p-2",
            "level": 1,
            "hitPoints": {
                "current": 10,
                "max": 10
            }
        }
    ]
}
```

### Architecture

- Domain : gestion des dégâts, élimination et fin de partie.
- Application : GetGameQuery et GetGameUseCase.
- API : GameConsultationResource et ExceptionMappers.
- Infrastructure : réutilisation de GameRepository.

### Tests

- HitPointsTest : 6 nouveaux tests.
- GameParticipantTest : 4 nouveaux tests.
- GameLifecycleTest : 16 tests.
- GetGameUseCaseTest : 19 tests.
- GameConsultationResourceTest : 15 tests.

Total P2 : 60 tests ajoutés.

### Intégration restante

- Authentification avec le module J2.
- Intégration des attaques avec H9.
- Synchronisation des points de vie avec le module Hero.
- Conservation de l'expérience et synchronisation des niveaux.
- Disponibilité des héros pour une nouvelle partie.
- Enregistrement des ressources et des dépendances.
- Partage du repository entre P1 et P2.
- Application du minimum de deux joueurs dans P3.