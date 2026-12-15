package epic.application.combat;

import combat.domain.Combat;
import epic.application.partie.AutorisationPartie;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.CombatIntrouvableException;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class ConsulterCombat {

    private final DepotParties parties;
    private final AutorisationPartie autorisation;
    private final CombatOutputAssembler assembler;

    public ConsulterCombat(
            DepotParties parties,
            HeroRepository heroes
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.autorisation = new AutorisationPartie(
                parties,
                heroes
        );
        this.assembler = new CombatOutputAssembler();
    }

    public CombatOutput executer(
            String partieId,
            PlayerId joueurId
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        synchronized (partie) {
            Combat combat = partie.getCombat()
                    .orElseThrow(
                            () -> new CombatIntrouvableException(
                                    partieId
                            )
                    );

            return assembler.construire(partie, combat);
        }
    }
}