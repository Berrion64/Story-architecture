package epic.application.hero.item;

import epic.domain.hero.identity.HeroId;

public interface GameParticipation {

    boolean isEliminatedFromGameInProgress(HeroId hero);
}
