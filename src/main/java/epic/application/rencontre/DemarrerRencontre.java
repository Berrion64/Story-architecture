package epic.application.rencontre;



import epic.application.combat.GestionToursCombat;
import combat.domain.CalculateurInitiative;
import combat.domain.Combat;
import combat.domain.CreatureParticipant;
import combat.domain.GestionRencontres;
import combat.domain.HerosParticipant;
import combat.domain.JournalEvenements;
import combat.domain.Participant;
import combat.domain.SystemeAttaque;
import combat.domain.des.LanceurDeDes;
import epic.application.combat.CombatOutput;
import epic.application.combat.CombatOutputAssembler;
import epic.application.inventaire.RechercheHero;
import epic.application.partie.AutorisationPartie;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.CombatDejaEnCoursException;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.PartieTermineeException;
import epic.domain.partie.RencontreDejaRemporteeException;
import epic.domain.partie.RencontreIntrouvableException;
import epic.domain.partie.RencontresRemportees;
import epic.domain.player.identity.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DemarrerRencontre {

    private final DepotParties parties;
    private final RencontresRemportees remportees;
    private final RechercheHero rechercheHero;
    private final AutorisationPartie autorisation;
    private final LanceurDeDes des;
    private final JournalEvenements journal;

    private final CombatOutputAssembler assembler =
            new CombatOutputAssembler();

    public DemarrerRencontre(
            DepotParties parties,
            RencontresRemportees remportees,
            HeroRepository heroes,
            LanceurDeDes des,
            JournalEvenements journal
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.remportees = Objects.requireNonNull(remportees);
        this.rechercheHero = new RechercheHero(heroes);
        this.autorisation = new AutorisationPartie(
                parties, heroes
        );
        this.des = Objects.requireNonNull(des);
        this.journal = Objects.requireNonNull(journal);
    }

    public CombatOutput executer(
            String partieId,
            String rencontreId,
            PlayerId joueurId
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        synchronized (partie) {
            GestionRencontres catalogue =
                    new GestionRencontres();

            verifierDemarrage(
                    partie,
                    rencontreId,
                    catalogue
            );

            List<Participant> participants =
                    new ArrayList<>();

            partie.getGroupe()
                    .stream()
                    .map(rechercheHero::obtenir)
                    .map(HerosParticipant::new)
                    .forEach(participants::add);

            boolean herosVivants = participants.stream()
                    .anyMatch(
                            Participant::estCapableDeCombattre
                    );

            if (!herosVivants) {
                partie.terminer();
                parties.sauver(partie);

                throw new PartieTermineeException(
                        "démarrer une rencontre"
                );
            }

            catalogue.creerRencontre(rencontreId)
                    .stream()
                    .map(CreatureParticipant::new)
                    .forEach(participants::add);

            Combat combat = new Combat(
                    participants,
                    partieId,
                    journal,
                    des
            );

            combat.configurerAttaque(
                    new SystemeAttaque(des),
                    0,
                    1,
                    4,
                    0
            );

            combat.initialiserOrdreInitiative(
                    new CalculateurInitiative(des)
            );

            partie.associerCombat(
                    rencontreId,
                    combat
            );

            parties.sauver(partie);

            journal.logEvenement(
                    partieId,
                    "Début de la rencontre : " + rencontreId
            );

            new GestionToursCombat(parties, remportees)
                    .jouerToursCreatures(partie, combat);

            return assembler.construire(
                    partie, combat
            );
        }
    }

    private void verifierDemarrage(
            Partie partie,
            String rencontreId,
            GestionRencontres catalogue
    ) {
        if (partie.estTerminee()) {
            throw new PartieTermineeException(
                    "démarrer une rencontre"
            );
        }

        if (partie.estEnCombat()) {
            throw new CombatDejaEnCoursException();
        }

        if (!catalogue.getIdentifiants()
                .contains(rencontreId)) {
            throw new RencontreIntrouvableException(
                    rencontreId
            );
        }

        if (remportees.trouver(
                partie.getId(),
                rencontreId
        ).isPresent()) {
            throw new RencontreDejaRemporteeException(
                    rencontreId
            );
        }
    }
}