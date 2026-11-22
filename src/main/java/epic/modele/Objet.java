package epic.modele;

/**
 * Un objet précis (un exemplaire) qui peut se trouver dans l'inventaire d'un héros (§7 du PDF).
 * Chaque sorte d'objet est un type distinct ({@link Arme}, {@link Armure}, {@link PotionSoin}) :
 * aucun champ « inutilisé = null ».
 */
public interface Objet {

    /** Identifiant unique de CET exemplaire. */
    String id();

    /** Clé du catalogue (ex. {@code epee_longue}) : identifie le modèle d'objet. */
    String cle();

    String nom();

    TypeObjet type();

    /** Description lisible pour l'affichage (« Dégâts 1d8 (Force) »…). */
    String description();
}
