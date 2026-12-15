package epic.lobby.application;

import epic.lobby.domain.LobbyHero;

import java.util.List;

public interface GameCreator {

    String create(List<LobbyHero> heroes);
}