package epic.domain.heros;

import epic.domain.hero.entity.Hero;

import java.util.Optional;

public class Equipement {
    private final RestrictionsClasse restrictions;

    public Equipement(RestrictionsClasse restrictions) {
        this.restrictions = restrictions;
    }

    public Arme equiperArme(Hero hero, String objetId) {
        return equiperDeType(hero, objetId, Arme.class, "une arme");
    }

    public Armure equiperArmure(Hero hero, String objetId) {
        return equiperDeType(hero, objetId, Armure.class, "une armure");
    }

    public Equipable equiper(Hero hero, String objetId) {
        return equiperDeType(hero, objetId, Equipable.class, "un équipement");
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

    private <T extends Equipable> T equiperDeType(Hero hero, String objetId, Class<T> type, String typeAttendu) {
        T equipable = exigerType(hero.trouverObjet(objetId), type, typeAttendu);
        exigerCompatibilite(hero, equipable);
        hero.equiper(equipable);
        return equipable;
    }

    private static <T extends Equipable> T exigerType(Objet objet, Class<T> type, String typeAttendu) {
        if (!type.isInstance(objet)) {
            throw new TypeObjetInvalideException(objet.nom(), typeAttendu);
        }
        return type.cast(objet);
    }

    private void exigerCompatibilite(Hero hero, Equipable equipable) {
        if (!restrictions.autorise(ClasseHeros.depuis(hero.getHeroClass()), equipable)) {
            throw new EquipementIncompatibleException(hero.getHeroClass(), equipable.nom());
        }
    }
}
