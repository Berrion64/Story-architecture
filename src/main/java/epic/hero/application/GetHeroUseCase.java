package epic.hero.application;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroRepository;

public class GetHeroUseCase {
    private final HeroRepository heroes;
    private final HeroOutputAssembler assembler;

    public GetHeroUseCase(HeroRepository heroes, HeroOutputAssembler assembler) {
        this.heroes = heroes;
        this.assembler = assembler;
    }

    public HeroOutput execute(GetHeroQuery query) {
        Hero hero = heroes.get(query.heroId());
        hero.ensureOwnedBy(query.caller());
        return assembler.from(hero);
    }
}
