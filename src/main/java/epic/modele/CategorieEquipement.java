package epic.modele;

/**
 * Catégories d'équipement du §5 du PDF (« Restrictions d'équipement par classe »).
 * Un équipement appartient à une ou plusieurs catégories; une classe est autorisée à en utiliser certaines.
 * Ajouter une catégorie = ajouter une constante ici, sans toucher à la logique d'équipement.
 */
public enum CategorieEquipement {
    ARME_DE_MELEE,
    EPEE,
    HACHE,
    MASSE,
    DAGUE,
    BATON,
    ARC,
    ARMURE_LEGERE,
    ARMURE_LOURDE
}
