package epic.domain.partie;

import epic.domain.erreur.Exiger;

import java.util.ArrayList;
import java.util.List;

public class Partie {
    private final String id;
    private final List<String> groupe;
    private String combatActifId;
    private boolean terminee;

    public Partie(String id, List<String> groupe) {
        this.id = Exiger.texte(id, "id");
        this.groupe = new ArrayList<>(Exiger.present(groupe, "groupe"));
    }

    public String getId() { return id; }

    public List<String> getGroupe() { return List.copyOf(groupe); }

    public boolean contientHeros(String herosId) { return groupe.contains(herosId); }

    public void demarrerCombat(String combatId) { combatActifId = combatId; }

    public void terminerCombat() { combatActifId = null; }

    public void terminer() { terminee = true; }

    public boolean estEnCombat() { return combatActifId != null; }

    public boolean estTerminee() { return terminee; }
}
