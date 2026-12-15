package epic.lobby.application;

import epic.lobby.domain.HeroId;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;

public record SelectHeroCommand(LobbyId lobbyId, PlayerId caller, PlayerId player, HeroId heroId) {}
