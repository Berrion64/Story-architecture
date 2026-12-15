package epic.application.inventaire;

import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;

public final class AutorisationInventaire {

    private final RechercheHero rechercheHero;

    public AutorisationInventaire(HeroRepository heroes) {
        this.rechercheHero = new RechercheHero(heroes);
    }

    public void verifier(PlayerId joueurId, String herosId) {
        if (joueurId == null) {
            throw new NotAuthenticatedException();
        }

        Hero hero = rechercheHero.obtenir(herosId);

        if (!hero.getOwnerId().equals(joueurId)) {
            throw new ForbiddenActionException(
                    "Cannot access another player's inventory"
            );
        }
    }
}