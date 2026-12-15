package epic.game.application.port;

import epic.game.domain.GameParticipant;

import java.util.Optional;

public interface HeroGateway {

    Optional<GameParticipant> findById(String heroId);
}
