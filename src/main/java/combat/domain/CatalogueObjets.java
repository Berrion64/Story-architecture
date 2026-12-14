package combat.domain;

import java.util.Map;
import java.util.Set;

public final class CatalogueObjets {
    private CatalogueObjets() {}

    private static final Map<String, ObjetModele> MODELES = Map.ofEntries(
        Map.entry("epee_longue", new ObjetModele("Épée longue", TypeObjet.ARME, 1, 8, 0, 0, "force", Set.of("Guerrier", "Clerc"))),
        Map.entry("dague", new ObjetModele("Dague", TypeObjet.ARME, 1, 4, 0, 0, "dexterite", Set.of("Guerrier", "Mage", "Clerc", "Rôdeur"))),
        Map.entry("masse", new ObjetModele("Masse d'armes", TypeObjet.ARME, 1, 6, 0, 0, "force", Set.of("Guerrier", "Clerc"))),
        Map.entry("baton", new ObjetModele("Bâton", TypeObjet.ARME, 1, 6, 0, 0, "force", Set.of("Mage", "Clerc"))),
        Map.entry("arc_court", new ObjetModele("Arc court", TypeObjet.ARME, 1, 6, 0, 0, "dexterite", Set.of("Rôdeur"))),
        Map.entry("armure_cuir", new ObjetModele("Armure de cuir", TypeObjet.ARMURE, 0, 0, 0, 11, null, Set.of("Rôdeur"))),
        Map.entry("cotte_mailles", new ObjetModele("Cotte de mailles", TypeObjet.ARMURE, 0, 0, 0, 16, null, Set.of("Guerrier", "Clerc"))),
        Map.entry("robe", new ObjetModele("Robe", TypeObjet.ARMURE, 0, 0, 0, 10, null, Set.of("Guerrier", "Mage", "Clerc", "Rôdeur"))),
        Map.entry("potion_soin", new ObjetModele("Potion de soin", TypeObjet.POTION, 2, 4, 2, 0, null, Set.of()))
    );

    public static ObjetInventaire creerObjet(String cle) {
        ObjetModele m = MODELES.get(cle);
        if (m == null) throw new IllegalArgumentException("Objet inconnu du catalogue : " + cle);
        return new ObjetInventaire(cle, m.nom, m.type, m.nbDes, m.facesDes, m.bonusSoin,
                m.classeArmure, m.caracteristique, m.classesAutorisees);
    }

    private record ObjetModele(String nom, TypeObjet type, int nbDes, int facesDes,
                               int bonusSoin, int classeArmure, String caracteristique,
                               Set<String> classesAutorisees) {}
}
