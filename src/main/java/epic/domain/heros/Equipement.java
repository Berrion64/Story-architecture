package epic.domain.heros;

import java.util.Optional;
import epic.domain.hero.entity.Hero;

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

    public Arme equiperArme(Hero hero, String objetId) {
        return equiperDeType(hero, objetId, Arme.class, "une arme");
    }

    public Armure equiperArmure(Hero hero, String objetId) {
        return equiperDeType(hero, objetId, Armure.class, "une armure");
    }

    public Equipable equiper(Hero hero, String objetId) {
        return equiperDeType(
                hero, objetId, Equipable.class, "un équipement"
        );
    }

    public Optional<Arme> getArmeEquipee(Hero hero) {
        return hero.armeEquipee();
    }

    public Optional<Armure> getArmureEquipee(Hero hero) {
        return hero.armureEquipee();
    }

    public int getCABase(Hero hero) {
        return hero.classeArmureBase();
    }

    private <T extends Equipable> T equiperDeType(
            Hero hero,
            String objetId,
            Class<T> type,
            String typeAttendu
    ) {
        T equipable = exigerType(
                hero.trouverObjet(objetId),
                type,
                typeAttendu
        );

        hero.equiper(equipable);

        return equipable;
    }
}
