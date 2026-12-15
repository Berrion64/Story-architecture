package epic.lobby.application;

import epic.lobby.domain.PlayerId;

public interface Authentication {

    PlayerId identify(String authorizationHeader);
}
