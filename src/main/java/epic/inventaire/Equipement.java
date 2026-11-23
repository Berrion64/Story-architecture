package epic.inventaire;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Equipable;
import epic.modele.Heros;
import epic.modele.Objet;

import java.util.Optional;

public class Equipement {
    private final RestrictionsClasse restrictions;

    public Equipement(RestrictionsClasse restrictions) {
        this.restrictions = restrictions;
    }

    public Arme equiperArme(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Arme.class, "une arme");
    }

    public Armure equiperArmure(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Armure.class, "une armure");
    }

    public Equipable equiper(Heros heros, String objetId) {
        return equiperDeType(heros, objetId, Equipable.class, "un équipement");
    }

    public Optional<Arme> getArmeEquipee(Heros heros) {
        return heros.armeEquipee();
    }

    public Optional<Armure> getArmureEquipee(Heros heros) {
        return heros.armureEquipee();
    }

    public int getCABase(Heros heros) {
        return heros.classeArmureBase();
    }

    private <T extends Equipable> T equiperDeType(Heros heros, String objetId, Class<T> type, String typeAttendu) {
        T equipable = exigerType(heros.trouverObjet(objetId), type, typeAttendu);
        exigerCompatibilite(heros, equipable);
        heros.equiper(equipable);
        return equipable;
    }

    private static <T extends Equipable> T exigerType(Objet objet, Class<T> type, String typeAttendu) {
        if (!type.isInstance(objet)) {
            throw new TypeObjetInvalideException(objet.nom(), typeAttendu);
        }
        return type.cast(objet);
    }

    private void exigerCompatibilite(Heros heros, Equipable equipable) {
        if (!restrictions.autorise(heros.getClasse(), equipable)) {
            throw new EquipementIncompatibleException(heros.getClasse(), equipable.nom());
        }
    }
}
