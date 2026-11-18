package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Partie;

import java.util.HashMap;
import java.util.Map;

/** Dépôts en mémoire (mock de A pour les héros et de B pour les parties). À remplacer à l'intégration. */
public class DepotsMemoire {
    private final Map<String, Heros> heros = new HashMap<>();
    private final Map<String, Partie> parties = new HashMap<>();

    public Heros getHeros(String id) { return heros.get(id); }
    public Partie getPartie(String id) { return parties.get(id); }
    public Heros sauver(Heros h) { heros.put(h.getId(), h); return h; }
    public Partie sauver(Partie p) { parties.put(p.getId(), p); return p; }
    public void vider() { heros.clear(); parties.clear(); }
}
