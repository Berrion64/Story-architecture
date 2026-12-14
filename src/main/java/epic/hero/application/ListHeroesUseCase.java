package epic.hero.application;

import epic.hero.domain.HeroRepository;
import java.util.List;

public class ListHeroesUseCase {
    private final HeroRepository heroes;
    private final HeroOutputAssembler assembler;

    public ListHeroesUseCase(HeroRepository heroes, HeroOutputAssembler assembler) {
        this.heroes = heroes;
        this.assembler = assembler;
    }

    public List<HeroSummaryOutput> execute(ListHeroesQuery query) {
        return heroes.findAllOwnedBy(query.owner()).stream().map(assembler::summaryFrom).toList();
    }
}
