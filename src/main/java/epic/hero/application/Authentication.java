package epic.hero.application;

import epic.hero.domain.PlayerId;

public interface Authentication {

    PlayerId identify(String authorizationHeader);
}
