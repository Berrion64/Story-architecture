package epic;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.ability.AbilityScore;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.resource.MagicPoints;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

final class HeroMock {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private static final Map<Ability, Integer> SCORES = Map.of(
            Ability.STRENGTH, 14,
            Ability.DEXTERITY, 12,
            Ability.CONSTITUTION, 14,
            Ability.INTELLIGENCE, 10,
            Ability.WISDOM, 10,
            Ability.CHARISMA, 10);

    private HeroMock() {}

    static Hero creer(HeroClass classe) {
        return creer(classe, SCORES);
    }

    static Hero guerrier() {
        return creer(HeroClass.WARRIOR);
    }

    static Hero avecCaracteristique(HeroClass classe, Ability ability, int valeur) {
        Map<Ability, Integer> scores = new EnumMap<>(SCORES);
        scores.put(ability, valeur);
        return creer(classe, scores);
    }

    static Hero guerrierAvecPv(int pvActuels, int pvMax) {
        return blesser(construire(HeroClass.WARRIOR, SCORES, pvMax), pvActuels);
    }

    static Hero blesser(Hero hero, int pvRestants) {
        hero.takeDamage(hero.getHitPoints().max() - pvRestants);
        return hero;
    }

    private static Hero creer(HeroClass classe, Map<Ability, Integer> scores) {
        int constitution = new AbilityScore(scores.get(Ability.CONSTITUTION)).modifier();
        return construire(classe, scores, HitPoints.full(classe.baseHitPoints(), constitution).max());
    }

    private static Hero construire(HeroClass classe, Map<Ability, Integer> scores, int pvMax) {
        Map<Ability, AbilityScore> abilities = new EnumMap<>(Ability.class);
        scores.forEach((ability, valeur) -> abilities.put(ability, new AbilityScore(valeur)));

        return new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                nomUnique(SEQUENCE.incrementAndGet()),
                Species.HUMAN,
                classe,
                new Abilities(abilities),
                new HitPoints(pvMax, pvMax),
                MagicPoints.full(classe.initialMagic()),
                new InitialEquipment(classe.initialWeaponId(), classe.initialArmorId())
        );
    }

    private static HeroName nomUnique(int numero) {
        StringBuilder suffixe = new StringBuilder();
        for (int reste = numero; reste > 0; reste /= 26) {
            suffixe.append((char) ('a' + reste % 26));
        }
        return new HeroName("Hero " + suffixe);
    }
}
