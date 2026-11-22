package epic.inventaire;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Caracteristique;
import epic.modele.Equipable;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.Optional;

/**
 * Équiper / changer d'arme et d'armure, et calcul de la classe d'armure (§7 du PDF).
 * <p>
 * Ces méthodes ne savent rien du combat : en combat, changer d'arme consomme l'action principale, et c'est
 * C (qui gère les tours) qui décide s'il peut appeler {@link #equiperArme(Heros, String)}.
 */
public class Equipement {
    private final RestrictionsClasse restrictions;

    public Equipement(RestrictionsClasse restrictions) {
        this.restrictions = restrictions;
    }

    /** Équipe (ou change) l'arme principale. Utilisé par C pour l'action « changer d'arme ». */
    public Arme equiperArme(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Arme.class, "une arme");
    }

    public Armure equiperArmure(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Armure.class, "une armure");
    }

    /** Équipe l'objet selon sa nature (arme ou armure). */
    public Equipable equiper(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Equipable.class, "un équipement");
    }

    public Optional<Arme> getArmeEquipee(Heros heros) {
        return heros.getInventaire().armeEquipee();
    }

    public Optional<Armure> getArmureEquipee(Heros heros) {
        return heros.getInventaire().armureEquipee();
    }

    /**
     * Pour C : CA fournie par l'équipement. Sans armure : 10 + mod. de Dextérité; cuir : 11 + mod. de Dextérité;
     * mailles : 16. C y ajoute les bonus temporaires (se défendre, bénédiction, défense renforcée).
     */
    public int getCABase(Heros heros) {
        int modificateurDexterite = heros.getModificateur(Caracteristique.DEXTERITE);
        return getArmureEquipee(heros)
                .map(armure -> armure.calculerCA(modificateurDexterite))
                .orElse(Armure.CA_SANS_ARMURE + modificateurDexterite);
    }

    private <T extends Equipable> T equiperDeType(Heros heros, String objetId, Class<T> type, String libelle) {
        Objet objet = heros.getInventaire().trouver(objetId);
        if (!type.isInstance(objet)) {
            throw new ErreurJeu(CodeErreur.TYPE_OBJET_INVALIDE, "« " + objet.nom() + " » n'est pas " + libelle);
        }
        T equipable = type.cast(objet);
        verifierCompatibilite(heros, equipable);
        equipable.equiperSur(heros.getInventaire());
        return equipable;
    }

    private void verifierCompatibilite(Heros heros, Equipable equipable) {
        if (!restrictions.autorise(heros.getClasse(), equipable)) {
            throw new ErreurJeu(CodeErreur.EQUIPEMENT_INCOMPATIBLE,
                    heros.getClasse().getNom() + " ne peut pas utiliser « " + equipable.nom() + " »");
        }
    }
}
