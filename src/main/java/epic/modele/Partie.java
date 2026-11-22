package epic.modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure Partie de l'étape 0 (mock). Sera remplacée par la vraie classe de B.
 * <p>
 * Ce que E exige de la vraie classe : {@code getId, getGroupe (ids des héros), estEnCombat, estTerminee}.
 */
public class Partie {
    private final String id;
    private final List<String> groupe;
    private String combatActifId;
    private boolean terminee;

    public Partie(String id, List<String> groupe) {
        this.id = id;
        this.groupe = new ArrayList<>(groupe);
    }

    public String getId() { return id; }

    /** Identifiants des héros du groupe. */
    public List<String> getGroupe() { return List.copyOf(groupe); }

    public String getCombatActifId() { return combatActifId; }
    public void setCombatActifId(String combatActifId) { this.combatActifId = combatActifId; }

    /** Une partie ne peut avoir qu'un seul combat actif à la fois (§2 du PDF). */
    public boolean estEnCombat() { return combatActifId != null; }

    /** Vrai lorsque tous les héros sont vaincus : la partie prend fin (§2 du PDF). */
    public boolean estTerminee() { return terminee; }
    public void setTerminee(boolean terminee) { this.terminee = terminee; }
}
