package epic.lobby.application;

import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;

public record LaunchGameCommand(LobbyId lobbyId, PlayerId caller) {}
