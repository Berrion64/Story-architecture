package epic.lobby.infrastructure;

import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.lobby.application.GameCreator;
import epic.lobby.domain.HeroInGameException;
import epic.lobby.domain.LobbyHero;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class GameCreatorAdapter implements GameCreator {

    private final DepotParties parties;

    public GameCreatorAdapter(DepotParties parties) {
        this.parties = Objects.requireNonNull(parties);
    }

    @Override
    public String create(List<LobbyHero> heroes) {
        synchronized (parties) {
            for (LobbyHero hero : heroes) {
                if (parties.trouverPartieDuHeros(
                        hero.id().value()
                ).isPresent()) {
                    throw new HeroInGameException(hero.id());
                }
            }

            List<String> groupe = heroes.stream()
                    .map(hero -> hero.id().value())
                    .toList();

            Partie partie = new Partie(
                    "g-" + UUID.randomUUID(),
                    groupe
            );

            parties.sauver(partie);

            return partie.getId();
        }
    }
}