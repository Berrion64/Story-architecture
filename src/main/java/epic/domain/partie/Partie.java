package epic.domain.partie;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.EtatCombat;
import combat.domain.Participant;
import epic.domain.erreur.Exiger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Partie {

    private final String id;
    private final List<String> groupe;
    private String combatActifId;
    private Combat combat;
    private boolean terminee;
    private String rencontreActuelleId;

    public Partie(String id, List<String> groupe) {
        this.id = Exiger.texte(id, "id");
        this.groupe = new ArrayList<>(
                Exiger.present(groupe, "groupe")
        );
    }

    public String getId() {
        return id;
    }

    public List<String> getGroupe() {
        return List.copyOf(groupe);
    }

    public boolean contientHeros(String herosId) {
        return groupe.contains(herosId);
    }

    public void demarrerCombat(String combatId) {
        verifierDemarragePossible();

        combatActifId = Exiger.texte(
                combatId, "combatId"
        );

        combat = null;
        this.rencontreActuelleId = null;
    }

    public void terminerCombat() {
        if (combat != null
                && combat.getEtat() == EtatCombat.EN_COURS) {
            throw new IllegalStateException(
                    "Le véritable combat est encore en cours."
            );
        }

        combatActifId = null;
    }

    public void terminer() {
        if (estEnCombat()) {
            throw new IllegalStateException(
                    "Impossible de terminer une partie pendant un combat."
            );
        }

        terminee = true;
    }

    public boolean estEnCombat() {
        if (combat != null) {
            return combat.getEtat() == EtatCombat.EN_COURS;
        }

        return combatActifId != null;
    }

    public boolean estTerminee() {
        return terminee;
    }

    public Optional<Combat> getCombat() {
        return Optional.ofNullable(combat);
    }

    public void associerCombat(Combat combat) {
        if (combat == null) {
            throw new IllegalArgumentException(
                    "Le combat est obligatoire."
            );
        }

        verifierDemarragePossible();

        if (!id.equals(combat.getPartieId())) {
            throw new IllegalArgumentException(
                    "Le combat appartient à une autre partie."
            );
        }

        if (combat.getEtat() != EtatCombat.EN_COURS) {
            throw new IllegalArgumentException(
                    "Le combat doit être en cours."
            );
        }

        verifierParticipants(combat);

        this.combat = combat;
        this.combatActifId = null;
        this.rencontreActuelleId = null;
    }

    private void verifierDemarragePossible() {
        if (terminee) {
            throw new IllegalStateException(
                    "La partie est terminée."
            );
        }

        if (estEnCombat()) {
            throw new IllegalStateException(
                    "Un combat est déjà en cours."
            );
        }
    }

    private void verifierParticipants(Combat combat) {
        Set<String> herosDuCombat = combat.getParticipants()
                .stream()
                .filter(p -> p.getEquipe() == EquipeCombat.HEROS)
                .map(Participant::getId)
                .collect(Collectors.toSet());

        Set<String> herosDeLaPartie = new HashSet<>(groupe);

        if (!herosDuCombat.equals(herosDeLaPartie)) {
            throw new IllegalArgumentException(
                    "Les héros du combat doivent correspondre au groupe."
            );
        }

        boolean contientCreature = combat.getParticipants()
                .stream()
                .anyMatch(p -> p.getEquipe() == EquipeCombat.CREATURES);

        if (!contientCreature) {
            throw new IllegalArgumentException(
                    "Le combat doit contenir au moins une créature."
            );
        }
    }

    public Optional<String> getRencontreActuelleId() {
        return Optional.ofNullable(rencontreActuelleId);
    }

    public void associerCombat(
            String rencontreId,
            Combat combat
    ) {
        String identifiant = Exiger.texte(
                rencontreId, "rencontreId"
        );

        associerCombat(combat);

        this.rencontreActuelleId = identifiant;
    }
}