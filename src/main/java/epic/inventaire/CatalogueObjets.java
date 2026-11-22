package epic.inventaire;

import epic.modele.Objet;

/** Fabrique des exemplaires d'objets à partir d'une clé du catalogue (§7 du PDF). */
public interface CatalogueObjets {

    /**
     * Crée un NOUVEL exemplaire (identifiant unique) de l'objet.
     *
     * @throws epic.shared.ErreurJeu {@code OBJET_INTROUVABLE} si la clé est inconnue
     */
    Objet creer(String cle);
}
