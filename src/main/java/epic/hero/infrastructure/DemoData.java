package epic.hero.infrastructure;

import epic.hero.domain.ChosenAbilities;
import epic.hero.domain.HeroFactory;
import epic.hero.domain.HeroId;
import epic.hero.domain.PlayerId;

public final class DemoData {
    private static final PlayerId ARIA = new PlayerId("p-7f3a");
    private static final PlayerId BRAM = new PlayerId("p-91bc");
    private static final PlayerId CARA = new PlayerId("p-c204");

    private DemoData() {}

    public static InMemoryStorage seed(InMemoryStorage storage) {
        storage.authentication().register("jeton-aria", ARIA);
        storage.authentication().register("jeton-bram", BRAM);
        storage.authentication().register("jeton-cara", CARA);
        HeroFactory factory = new HeroFactory();
        storage.heroes().save(factory.create(new HeroId("h-3"), ARIA, "Thorin", "DWARF", "WARRIOR",
                new ChosenAbilities(15, 12, 14, 8, 10, 10)));
        storage.heroes().save(factory.create(new HeroId("h-4"), ARIA, "Lyra", "ELF", "RANGER",
                new ChosenAbilities(10, 15, 12, 12, 13, 10)));
        storage.heroes().save(factory.create(new HeroId("h-8"), BRAM, "Eldrin", "ELF", "RANGER",
                new ChosenAbilities(9, 16, 12, 14, 12, 10)));
        storage.heroes().save(factory.create(new HeroId("h-9"), BRAM, "Garrok", "ORC", "WARRIOR",
                new ChosenAbilities(15, 10, 13, 6, 8, 8)));
        return storage;
    }
}
