package epic.modele;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Structure Partie (étape 0.1). ⚠ Sera remplacée par la vraie classe de B. */
public class Partie {
    private String id;
    private List<String> groupe = new ArrayList<>();   // ids des héros actifs
    private String combatActifId;                      // null = pas de combat
    private Set<String> rencontresRecompensees = new HashSet<>();

    public Partie() {}
    public Partie(String id, List<String> groupe) { this.id = id; this.groupe = groupe; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public List<String> getGroupe() { return groupe; }
    public void setGroupe(List<String> groupe) { this.groupe = groupe; }
    public String getCombatActifId() { return combatActifId; }
    public void setCombatActifId(String id) { this.combatActifId = id; }
    public Set<String> getRencontresRecompensees() { return rencontresRecompensees; }
    public void setRencontresRecompensees(Set<String> s) { this.rencontresRecompensees = s; }
}
