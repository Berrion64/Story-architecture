package epic.application.partie;

import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class AutorisationPartie {

    private final DepotParties parties;
    private final HeroRepository heroes;

    public AutorisationPartie(
            DepotParties parties,
            HeroRepository heroes
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.heroes = Objects.requireNonNull(heroes);
    }

    public void verifier(
            PlayerId joueurId,
            String partieId
    ) {
        if (joueurId == null) {
            throw new NotAuthenticatedException();
        }

        Partie partie = parties.obtenirPartie(partieId);

        boolean appartientAuGroupe = heroes.findByOwner(joueurId)
                .stream()
                .anyMatch(hero ->
                        partie.contientHeros(
                                hero.getId().toString()
                        )
                );

        if (!appartientAuGroupe) {
            throw new ForbiddenActionException(
                    "Cannot access another player's game"
            );
        }
    }
}