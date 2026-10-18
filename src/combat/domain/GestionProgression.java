package combat.domain;

import com.rpg.domaine.heros.Heros;
import rpg.creature.Creature;

import java.util.List;
import java.util.Objects;

/** Gère l'XP, les récompenses de rencontre et le repos des héros. */
public final class GestionProgression {
    private final JournalEvenements journal;
    private final String partieId;

    public GestionProgression(String partieId, JournalEvenements journal) {
        if (partieId == null || partieId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de partie est obligatoire.");
        }
        this.partieId = partieId;
        this.journal = journal;
    }

    /** Distribue l'XP en parts égales; le reste est distribué un point à la fois. */
    public void distribuerXP(List<HerosParticipant> heros, int xpTotal) {
        Objects.requireNonNull(heros, "La liste des héros est obligatoire.");
        if (heros.isEmpty()) throw new IllegalArgumentException("Il faut au moins un héros pour distribuer l'XP.");
        if (xpTotal < 0) throw new IllegalArgumentException("L'XP totale ne peut pas être négative.");
        int part = xpTotal / heros.size();
        int reste = xpTotal % heros.size();
        for (int i = 0; i < heros.size(); i++) {
            HerosParticipant participant = Objects.requireNonNull(heros.get(i), "Un héros ne peut pas être null.");
            int xpAttribue = part + (i < reste ? 1 : 0);
            int niveaux = participant.getHeros().gagnerExperience(xpAttribue);
            log(participant.getNom() + " reçoit " + xpAttribue + " XP" + (niveaux > 0 ? " et gagne " + niveaux + " niveau(x)." : "."));
        }
    }

    /**
     * Attribue les XP des créatures vaincues et marque la rencontre comme gagnée.
     * La liste doit contenir les participants-créatures de cette rencontre, tous vaincus.
     */
    public int recupererRecompenses(String identifiantRencontre,
                                    List<CreatureParticipant> creatures,
                                    List<HerosParticipant> heros,
                                    GestionRencontres gestionRencontres) {
        Objects.requireNonNull(creatures, "La liste des créatures est obligatoire.");
        Objects.requireNonNull(heros, "La liste des héros est obligatoire.");
        Objects.requireNonNull(gestionRencontres, "Le gestionnaire de rencontres est obligatoire.");
        if (creatures.isEmpty()) throw new IllegalArgumentException("La rencontre doit contenir des créatures.");
        if (heros.isEmpty()) throw new IllegalArgumentException("Il faut au moins un héros pour recevoir les récompenses.");
        if (creatures.stream().anyMatch(Objects::isNull)) throw new IllegalArgumentException("Une créature ne peut pas être null.");
        if (creatures.stream().anyMatch(c -> c.getCreature().estVivante())) {
            throw new IllegalStateException("Impossible de récupérer les récompenses : toutes les créatures doivent être vaincues.");
        }
        if (gestionRencontres.estGagnee(identifiantRencontre)) {
            throw new IllegalStateException("Les récompenses de cette rencontre ont déjà été récupérées.");
        }
        int xpTotal = creatures.stream().mapToInt(c -> c.getCreature().getExperience()).sum();
        // Marquer avant la distribution évite une seconde attribution si l'appel est répété.
        gestionRencontres.marquerGagnee(identifiantRencontre);
        distribuerXP(heros, xpTotal);
        log("Récompenses de " + identifiantRencontre + " récupérées : " + xpTotal + " XP distribués.");
        return xpTotal;
    }

    /** Effectue un repos seulement si aucun combat n'est en cours. */
    public void effectuerRepos(List<HerosParticipant> heros, boolean combatEnCours) {
        Objects.requireNonNull(heros, "La liste des héros est obligatoire.");
        if (combatEnCours) throw new IllegalStateException("Le repos est interdit pendant un combat.");
        if (heros.isEmpty()) throw new IllegalArgumentException("Il faut au moins un héros pour se reposer.");
        for (HerosParticipant participant : heros) {
            Objects.requireNonNull(participant, "Un héros ne peut pas être null.");
            participant.getHeros().reposer();
            participant.retirerTousLesEffets();
            log(participant.getNom() + " se repose : PV et magie restaurés, effets temporaires retirés.");
        }
    }

    private void log(String message) {
        if (journal != null) journal.logEvenement(partieId, message);
    }
}
