package epic.domain.hero.creation;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.resource.MagicPoints;
import epic.domain.hero.species.Species;
import epic.domain.heros.EquipementInitial;
import epic.domain.player.identity.PlayerId;

public final class HeroFactory {

    private final EquipementInitial equipementInitial;

    public HeroFactory() {
        this.equipementInitial = null;
    }

    public HeroFactory(EquipementInitial equipementInitial) {
        this.equipementInitial =
                java.util.Objects.requireNonNull(equipementInitial);
    }

    public Hero create(
            PlayerId owner,
            HeroName name,
            Species species,
            HeroClass type,
            BaseAbilities base
    ) {
        Abilities abilities = species.applyTo(base);

        Hero hero = new Hero(
                HeroId.generate(),
                owner,
                name,
                species,
                type,
                abilities,
                HitPoints.full(
                        type.baseHitPoints(),
                        abilities.getModifier(Ability.CONSTITUTION)
                ),
                MagicPoints.full(type.initialMagic()),
                new InitialEquipment(
                        type.initialWeaponId(),
                        type.initialArmorId()
                )
        );

        if (equipementInitial != null) {
            equipementInitial.attribuer(hero);
        }

        return hero;
    }
}