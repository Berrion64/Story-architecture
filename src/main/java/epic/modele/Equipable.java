package epic.modele;

import java.util.Set;

/** Objet que le héros peut équiper (arme ou armure). */
public interface Equipable extends Objet {

    /** Catégories auxquelles appartient cet équipement (sert aux restrictions par classe). */
    Set<CategorieEquipement> categories();

    /** Se place dans l'emplacement qui lui correspond (arme principale, armure principale…). */
    void equiperSur(Inventaire inventaire);
}
