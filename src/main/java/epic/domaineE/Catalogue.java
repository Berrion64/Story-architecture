package epic.domaineE;

import epic.modele.*;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static epic.modele.Caracteristique.DEXTERITE;
import static epic.modele.Caracteristique.FORCE;
import static epic.modele.ClasseHeros.*;

/**
 * Catalogue des objets + restrictions par classe.
 * ⚠ HYPOTHÈSES : valeurs à ajuster selon le PDF. Tout est centralisé ici.
 */
public final class Catalogue {
    public static final int MAX_INVENTAIRE = 10;

    private static final Set<ClasseHeros> TOUTES = EnumSet.allOf(ClasseHeros.class);
    private static final Map<String, Objet> MODELES = new LinkedHashMap<>();
    private static final AtomicInteger SEQ = new AtomicInteger();

    static {
        arme("epee_longue", "Épée longue", new De(1, 8, 0), FORCE, EnumSet.of(GUERRIER, CLERC));
        arme("dague", "Dague", new De(1, 4, 0), DEXTERITE, TOUTES);
        arme("masse", "Masse d'armes", new De(1, 6, 0), FORCE, EnumSet.of(GUERRIER, CLERC));
        arme("baton", "Bâton", new De(1, 6, 0), FORCE, EnumSet.of(MAGICIEN, CLERC));
        arme("arc_court", "Arc court", new De(1, 6, 0), DEXTERITE, EnumSet.of(GUERRIER, VOLEUR));
        armure("armure_cuir", "Armure de cuir", 11, EnumSet.of(GUERRIER, CLERC, VOLEUR));
        armure("cotte_mailles", "Cotte de mailles", 16, EnumSet.of(GUERRIER, CLERC));
        armure("robe", "Robe", 10, TOUTES);
        MODELES.put("potion_soin", new Objet(null, "potion_soin", TypeObjet.POTION, "Potion de soin",
                null, null, null, new De(2, 4, 2), null));
    }

    private Catalogue() {}

    private static void arme(String cle, String nom, De degats, Caracteristique c, Set<ClasseHeros> classes) {
        MODELES.put(cle, new Objet(null, cle, TypeObjet.ARME, nom, degats, c, null, null, classes));
    }
    private static void armure(String cle, String nom, int ca, Set<ClasseHeros> classes) {
        MODELES.put(cle, new Objet(null, cle, TypeObjet.ARMURE, nom, null, null, ca, null, classes));
    }

    /** Crée une instance (id unique) à partir d'une clé du catalogue ; null si inconnue. */
    public static Objet creerObjet(String cle) {
        Objet m = cle == null ? null : MODELES.get(cle);
        if (m == null) return null;
        return new Objet("obj" + SEQ.incrementAndGet(), m.cle(), m.type(), m.nom(),
                m.degats(), m.carac(), m.ca(), m.soin(), m.classes());
    }
}
