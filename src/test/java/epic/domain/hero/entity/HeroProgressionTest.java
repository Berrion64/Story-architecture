package epic.domain.hero.entity;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.ability.AbilityScore;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.progression.ExperienceProgression;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.resource.MagicPoints;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HeroProgressionTest {

    @Test
    void thorinLevelsUpOnFirstEliminationAndGainsNineHitPoints() {
        System.out.println("[HeroProgressionTest#thorinLevelsUp] 1. Creation de Thorin (Nain Guerrier, CON 14 -> 16)");
        Hero thorin = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 14, 8, 10, 10)
        );
        assertEquals(1, thorin.getLevel());
        assertEquals(0, thorin.getExperience());
        assertEquals(new HitPoints(15, 15), thorin.getHitPoints());

        System.out.println("[HeroProgressionTest#thorinLevelsUp] 2. Premiere elimination (+300 XP)");
        int gained = thorin.awardEliminationExperience();
        assertEquals(300, gained);
        assertEquals(2, thorin.getLevel());
        assertEquals(300, thorin.getExperience());
        assertEquals(new HitPoints(24, 24), thorin.getHitPoints());
        System.out.println("[HeroProgressionTest#thorinLevelsUp]    -> OK: niveau 2, 300 XP, PV = 24/24");

        System.out.println("[HeroProgressionTest#thorinLevelsUp] 3. Deuxieme elimination (600 XP -> reste niveau 2)");
        thorin.awardEliminationExperience();
        assertEquals(2, thorin.getLevel());
        assertEquals(600, thorin.getExperience());
        assertEquals(new HitPoints(24, 24), thorin.getHitPoints());

        System.out.println("[HeroProgressionTest#thorinLevelsUp] 4. Troisieme elimination (900 XP -> passe niveau 3, PV 33/33)");
        thorin.awardEliminationExperience();
        assertEquals(3, thorin.getLevel());
        assertEquals(900, thorin.getExperience());
        assertEquals(new HitPoints(33, 33), thorin.getHitPoints());
        System.out.println("[HeroProgressionTest#thorinLevelsUp]    -> OK: niveau 3, 900 XP, PV = 33/33");
    }

    @Test
    void woundedHeroGainsSameCurrentAndMaxHitPointsOnLevelUp() {
        System.out.println("[HeroProgressionTest#woundedHero] 1. Heros blesse (10/15 PV) a 0 XP");
        Hero wounded = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                Species.DWARF.applyTo(new BaseAbilities(15, 12, 14, 8, 10, 10)),
                new HitPoints(10, 15),
                MagicPoints.full(0),
                new InitialEquipment("longsword", java.util.Optional.of("chain-mail")),
                ExperienceProgression.initial()
        );

        wounded.awardEliminationExperience();
        assertEquals(2, wounded.getLevel());
        assertEquals(new HitPoints(19, 24), wounded.getHitPoints());
        System.out.println("[HeroProgressionTest#woundedHero]    -> OK: PV blesse passe de 10/15 a 19/24 (+9/+9)");
    }

    @Test
    void enforcesMinimumOneHitPointGainAndLevelFiveCap() {
        System.out.println("[HeroProgressionTest#minGainAndCap] 1. Heros CON faible (mod -4) -> gain min = 1 PV");
        Map<Ability, AbilityScore> lowConScores = new EnumMap<>(Ability.class);
        for (Ability ability : Ability.values()) {
            lowConScores.put(ability, new AbilityScore(10));
        }
        lowConScores.put(Ability.CONSTITUTION, new AbilityScore(2));

        Hero fragile = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Fragile"),
                Species.HUMAN,
                HeroClass.MAGE,
                new Abilities(lowConScores),
                new HitPoints(2, 2),
                MagicPoints.full(10),
                new InitialEquipment("staff", java.util.Optional.empty()),
                ExperienceProgression.initial()
        );
        fragile.awardEliminationExperience();
        assertEquals(2, fragile.getLevel());
        assertEquals(new HitPoints(3, 3), fragile.getHitPoints());
        System.out.println("[HeroProgressionTest#minGainAndCap]    -> OK: plancher +1 PV applique (2/2 -> 3/3)");

        System.out.println("[HeroProgressionTest#minGainAndCap] 2. Heros deja niveau 5 (6500 XP)");
        Hero maxHero = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Legend"),
                Species.HUMAN,
                HeroClass.RANGER,
                Species.HUMAN.applyTo(new BaseAbilities(10, 14, 10, 10, 10, 10)),
                new HitPoints(30, 30),
                MagicPoints.full(0),
                new InitialEquipment("bow", java.util.Optional.of("leather-armor")),
                new ExperienceProgression(5, 6500)
        );
        maxHero.awardEliminationExperience();
        assertEquals(5, maxHero.getLevel());
        assertEquals(6800, maxHero.getExperience());
        assertEquals(new HitPoints(30, 30), maxHero.getHitPoints());
        System.out.println("[HeroProgressionTest#minGainAndCap]    -> OK: niveau reste 5, XP = 6800, PV inchanges");
    }
}
