package epic.application.rencontre;

import combat.domain.GestionRencontres;
import epic.application.partie.AutorisationPartie;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.RencontresRemportees;
import epic.domain.player.identity.PlayerId;
import rpg.creature.Creature;

import java.util.List;
import java.util.Objects;

public final class ConsulterRencontres {

    private final DepotParties parties;
    private final RencontresRemportees remportees;
    private final AutorisationPartie autorisation;

    public ConsulterRencontres(
            DepotParties parties,
            RencontresRemportees remportees,
            HeroRepository heroes
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.remportees = Objects.requireNonNull(remportees);
        this.autorisation = new AutorisationPartie(
                parties, heroes
        );
    }

    public List<RencontreOutput> executer(
            String partieId,
            PlayerId joueurId
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        synchronized (partie) {
            GestionRencontres catalogue =
                    new GestionRencontres();

            return catalogue.getIdentifiants()
                    .stream()
                    .map(id -> construire(
                            partie, catalogue, id
                    ))
                    .toList();
        }
    }

    private RencontreOutput construire(
            Partie partie,
            GestionRencontres catalogue,
            String id
    ) {
        List<Creature> creatures =
                catalogue.creerRencontre(id);

        boolean terminee = remportees.trouver(
                partie.getId(), id
        ).isPresent();

        boolean disponible = !terminee
                && !partie.estEnCombat()
                && !partie.estTerminee();

        int experience = creatures.stream()
                .mapToInt(Creature::getExperience)
                .sum();

        return new RencontreOutput(
                id,
                nomRencontre(id),
                terminee,
                disponible,
                experience,
                creatures.stream()
                        .map(this::convertir)
                        .toList()
        );
    }

    private RencontreOutput.CreatureOutput convertir(
            Creature creature
    ) {
        return new RencontreOutput.CreatureOutput(
                creature.getNom(),
                creature.getPointsDeVieMax(),
                creature.getClasseArmure(),
                creature.getBonusInitiative(),
                creature.getExperience()
        );
    }

    private String nomRencontre(String id) {
        return switch (id) {
            case GestionRencontres.PATROUILLE_GOBELINE ->
                    "Patrouille gobeline";
            case GestionRencontres.CAMPEMENT_ORC ->
                    "Campement orc";
            case GestionRencontres.ANTRE_DU_TROLL ->
                    "Antre du troll";
            default -> throw new IllegalArgumentException(
                    "Rencontre inconnue : " + id
            );
        };
    }
}