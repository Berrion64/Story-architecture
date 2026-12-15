package epic.application.partie;

import epic.application.inventaire.RechercheHero;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class ConsulterPartie {

    private final DepotParties parties;
    private final RechercheHero rechercheHero;
    private final AutorisationPartie autorisation;

    public ConsulterPartie(
            DepotParties parties,
            HeroRepository heroes
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.rechercheHero = new RechercheHero(heroes);
        this.autorisation = new AutorisationPartie(
                parties, heroes
        );
    }

    public PartieOutput executer(
            String partieId,
            PlayerId joueurId
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        return new PartieOutput(
                partie.getId(),
                "COOPERATIVE",
                partie.estTerminee()
                        ? "FINISHED"
                        : "IN_PROGRESS",
                partie.estEnCombat(),
                partie.getGroupe()
                        .stream()
                        .map(rechercheHero::obtenir)
                        .map(this::versOutput)
                        .toList()
        );
    }

    private PartieOutput.HeroOutput versOutput(Hero hero) {
        return new PartieOutput.HeroOutput(
                hero.getId().toString(),
                hero.getOwnerId().toString(),
                hero.getName().value(),
                hero.getLevel(),
                hero.getExperience(),
                new PartieOutput.Points(
                        hero.getHitPoints().current(),
                        hero.getHitPoints().max()
                ),
                new PartieOutput.Points(
                        hero.getMagicPoints().current(),
                        hero.getMagicPoints().max()
                )
        );
    }
}