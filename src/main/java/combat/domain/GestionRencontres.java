package combat.domain;

import rpg.creature.Creature;
import rpg.creature.Gobelin;
import rpg.creature.Orc;
import rpg.creature.Troll;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


public final class GestionRencontres {
    public static final String PATROUILLE_GOBELINE = "patrouille-gobeline";
    public static final String CAMPEMENT_ORC = "campement-orc";
    public static final String ANTRE_DU_TROLL = "antre-du-troll";

    private final Set<String> rencontresGagnees = new HashSet<>();

    public List<Creature> creerRencontre(String identifiant) {
        verifierIdentifiant(identifiant);
        if (rencontresGagnees.contains(identifiant)) {
            throw new IllegalStateException("Cette rencontre a déjà été remportée dans cette partie : " + identifiant);
        }
        return switch (identifiant) {
            case PATROUILLE_GOBELINE -> List.of(new Gobelin(), new Gobelin(), new Gobelin());
            case CAMPEMENT_ORC -> List.of(new Orc(), new Orc(), new Gobelin());
            case ANTRE_DU_TROLL -> List.of(new Troll());
            default -> throw new IllegalArgumentException("Rencontre inconnue : " + identifiant);
        };
    }

    public void marquerGagnee(String identifiant) {
        verifierIdentifiant(identifiant);
        if (!estRencontreConnue(identifiant)) throw new IllegalArgumentException("Rencontre inconnue : " + identifiant);
        rencontresGagnees.add(identifiant);
    }

    public boolean estGagnee(String identifiant) {
        verifierIdentifiant(identifiant);
        return rencontresGagnees.contains(identifiant);
    }

    public Set<String> getRencontresGagnees() {
        return Set.copyOf(rencontresGagnees);
    }

    private static boolean estRencontreConnue(String identifiant) {
        return PATROUILLE_GOBELINE.equals(identifiant)
                || CAMPEMENT_ORC.equals(identifiant)
                || ANTRE_DU_TROLL.equals(identifiant);
    }

    private static void verifierIdentifiant(String identifiant) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de rencontre est obligatoire.");
        }
    }

    public List<String> getIdentifiants() {
        return List.of(
                PATROUILLE_GOBELINE,
                CAMPEMENT_ORC,
                ANTRE_DU_TROLL
        );
    }
}
