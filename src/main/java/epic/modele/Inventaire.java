package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Inventaire d'UN héros (§7 du PDF) : au maximum {@value #CAPACITE_MAX} objets, chaque exemplaire compte pour un.
 * <p>
 * C'est l'entité elle-même qui protège la règle de capacité : personne ne peut contourner le maximum
 * en modifiant directement une liste. Elle garde aussi l'arme et l'armure équipées (une seule de chaque).
 * Un objet équipé reste dans l'inventaire et compte dans la capacité.
 * Les méthodes sont synchronisées : deux requêtes simultanées ne peuvent pas dépasser la capacité.
 */
public final class Inventaire {
    public static final int CAPACITE_MAX = 10;

    private final List<Objet> objets = new ArrayList<>();
    private Arme armeEquipee;
    private Armure armureEquipee;

    /** Ajoute un objet; refuse si l'inventaire est plein. */
    public synchronized void ajouter(Objet objet) {
        Objects.requireNonNull(objet, "objet");
        if (estPlein()) {
            throw new ErreurJeu(CodeErreur.INVENTAIRE_PLEIN,
                    "Inventaire plein (maximum " + CAPACITE_MAX + " objets)");
        }
        objets.add(objet);
    }

    /** Retrouve un objet possédé par son identifiant. */
    public synchronized Objet trouver(String objetId) {
        return objets.stream()
                .filter(objet -> objet.id().equals(objetId))
                .findFirst()
                .orElseThrow(() -> new ErreurJeu(CodeErreur.OBJET_INTROUVABLE,
                        "Objet " + objetId + " absent de l'inventaire"));
    }

    /** Retire un objet; s'il était équipé, il est automatiquement déséquipé. */
    public synchronized Objet retirer(String objetId) {
        Objet objet = trouver(objetId);
        objets.removeIf(autre -> autre.id().equals(objetId));
        desequiperSiEquipe(objetId);
        return objet;
    }

    /** Équipe une arme possédée (remplace l'arme actuelle). */
    public synchronized void equiperArme(Arme arme) {
        trouver(arme.id());
        armeEquipee = arme;
    }

    /** Équipe une armure possédée (remplace l'armure actuelle). */
    public synchronized void equiperArmure(Armure armure) {
        trouver(armure.id());
        armureEquipee = armure;
    }

    public synchronized boolean estEquipe(String objetId) {
        return estArmeEquipee(objetId) || estArmureEquipee(objetId);
    }

    public synchronized Optional<Arme> armeEquipee() { return Optional.ofNullable(armeEquipee); }

    public synchronized Optional<Armure> armureEquipee() { return Optional.ofNullable(armureEquipee); }

    public synchronized List<Objet> objets() { return List.copyOf(objets); }

    public synchronized int taille() { return objets.size(); }

    public synchronized boolean estPlein() { return objets.size() >= CAPACITE_MAX; }

    private boolean estArmeEquipee(String objetId) {
        return armeEquipee != null && armeEquipee.id().equals(objetId);
    }

    private boolean estArmureEquipee(String objetId) {
        return armureEquipee != null && armureEquipee.id().equals(objetId);
    }

    private void desequiperSiEquipe(String objetId) {
        if (estArmeEquipee(objetId)) armeEquipee = null;
        if (estArmureEquipee(objetId)) armureEquipee = null;
    }
}
