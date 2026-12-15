package epic.infrastructure;

import combat.domain.Combat;
import combat.domain.CreatureParticipant;
import combat.domain.EquipeCombat;
import combat.domain.EtatCombat;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.partie.RencontresRemportees;
import epic.domain.recompense.TableRecompenses;

import java.util.Objects;
import java.util.Optional;

public final class RencontresRemporteesParCombat implements RencontresRemportees {
    private final DepotParties parties;
    private final RencontresRemportees enregistrees;
    private final TableRecompenses recompenses;

    public RencontresRemporteesParCombat(DepotParties parties, RencontresRemportees enregistrees,
                                         TableRecompenses recompenses) {
        this.parties = Objects.requireNonNull(parties);
        this.enregistrees = Objects.requireNonNull(enregistrees);
        this.recompenses = Objects.requireNonNull(recompenses);
    }

    @Override
    public Optional<Rencontre> trouver(String partieId, String rencontreId) {
        memoriserIssueDuCombat(partieId);
        return enregistrees.trouver(partieId, rencontreId);
    }

    @Override
    public void enregistrerRencontreRemportee(String partieId, Rencontre rencontre) {
        enregistrees.enregistrerRencontreRemportee(partieId, rencontre);
    }

    private void memoriserIssueDuCombat(String partieId) {
        parties.trouverPartie(partieId)
                .flatMap(this::rencontreRemportee)
                .ifPresent(rencontre -> enregistrees.enregistrerRencontreRemportee(partieId, rencontre));
    }

    private Optional<Rencontre> rencontreRemportee(Partie partie) {
        return partie.getRencontreActuelleId().flatMap(rencontreId -> partie.getCombat()
                .filter(combat -> combat.getEtat() == EtatCombat.TERMINE)
                .filter(combat -> combat.getEquipeGagnante() == EquipeCombat.HEROS)
                .flatMap(combat -> recompenses.pour(rencontreId)
                        .map(recompense -> new Rencontre(rencontreId, recompense.nom(),
                                experienceDesCreatures(combat), recompense.butin()))));
    }

    private static int experienceDesCreatures(Combat combat) {
        return combat.getParticipants().stream()
                .filter(CreatureParticipant.class::isInstance)
                .map(CreatureParticipant.class::cast)
                .mapToInt(creature -> creature.getCreature().getExperience())
                .sum();
    }
}
