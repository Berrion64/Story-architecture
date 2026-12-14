package epic.hero.application;

import epic.hero.domain.ChosenAbilities;
import epic.hero.domain.Hero;
import epic.hero.domain.HeroFactory;
import epic.hero.domain.HeroRepository;

public class CreateHeroUseCase {
    private final HeroFactory heroFactory;
    private final HeroRepository heroes;
    private final HeroOutputAssembler assembler;

    public CreateHeroUseCase(HeroFactory heroFactory, HeroRepository heroes, HeroOutputAssembler assembler) {
        this.heroFactory = heroFactory;
        this.heroes = heroes;
        this.assembler = assembler;
    }

    public HeroOutput execute(CreateHeroCommand command) {
        Hero hero = heroFactory.create(
                heroes.nextId(),
                command.owner(),
                command.name(),
                command.species(),
                command.heroClass(),
                chosenAbilitiesOf(command.abilities()));
        heroes.save(hero);
        return assembler.from(hero);
    }

    private ChosenAbilities chosenAbilitiesOf(CreateHeroCommand.Abilities abilities) {
        return new ChosenAbilities(
                abilities.strength(),
                abilities.dexterity(),
                abilities.constitution(),
                abilities.intelligence(),
                abilities.wisdom(),
                abilities.charisma());
    }
}
