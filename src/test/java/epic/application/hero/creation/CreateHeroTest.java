package epic.application.hero.creation;

import epic.application.player.creation.CreatePlayer;
import epic.application.player.creation.CreatePlayerCommand;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.repository.DuplicateHeroNameException;
import epic.domain.hero.species.Species;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateHeroTest {

    private static final PasswordHasher FAKE_HASHER = new PasswordHasher() {
        @Override
        public PasswordHash hash(RawPassword rawPassword) {
            return new PasswordHash("$argon2id$fake$" + rawPassword.value());
        }

        @Override
        public boolean matches(String rawPassword, PasswordHash passwordHash) {
            return passwordHash.value().equals("$argon2id$fake$" + rawPassword);
        }
    };

    @Test
    void verifiesBehavior() {
        System.out.println("[CreateHeroTest] 1. Creation du joueur Arthur");
        var players = new InMemoryPlayerRepository();
        var heroes = new InMemoryHeroRepository();
        var owner = new CreatePlayer(players, FAKE_HASHER)
                .execute(new CreatePlayerCommand("Arthur", "arthur@mail.com", "dragon-2026"))
                .getId();
        var service = new CreateHero(players, heroes, new HeroFactory());
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);

        System.out.println("[CreateHeroTest] 2. Creation du heros 'Aria'");
        service.execute(new CreateHeroCommand(owner, "Aria", Species.HUMAN, HeroClass.MAGE, base));
        System.out.println("[CreateHeroTest]    -> OK: heros 'Aria' cree");

        System.out.println("[CreateHeroTest] 3. Tentative de creation d'un doublon 'aria' (insensible a la casse)");
        assertThrows(
                DuplicateHeroNameException.class,
                () -> service.execute(new CreateHeroCommand(owner, "aria", Species.HUMAN, HeroClass.MAGE, base))
        );
        System.out.println("[CreateHeroTest]    -> OK: DuplicateHeroNameException levee");

        assertEquals(1, heroes.findByOwner(owner).size());
        System.out.println("[CreateHeroTest]    -> OK: nombre de heros du joueur = " + heroes.findByOwner(owner).size());
    }

    @Test
    void shouldAssociateMultipleHeroesWithSamePlayer() {
        var players = new InMemoryPlayerRepository();
        var heroes = new InMemoryHeroRepository();

        var owner = new CreatePlayer(players, FAKE_HASHER)
                .execute(new CreatePlayerCommand(
                        "Alexandre",
                        "alexandre@mail.com",
                        "dragon-2026"
                ))
                .getId();

        var service = new CreateHero(players, heroes, new HeroFactory());

        service.execute(new CreateHeroCommand(
                owner,
                "Arthur",
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 12, 13, 10, 10, 10)
        ));

        service.execute(new CreateHeroCommand(
                owner,
                "Merlin",
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 10, 10, 15, 12, 10)
        ));

        var ownedHeroes = heroes.findByOwner(owner);

        assertEquals(2, ownedHeroes.size());

        assertTrue(ownedHeroes.stream()
                .allMatch(hero -> hero.getOwnerId().equals(owner)));

        assertTrue(ownedHeroes.stream()
                .anyMatch(hero -> hero.getName().value().equals("Arthur")));

        assertTrue(ownedHeroes.stream()
                .anyMatch(hero -> hero.getName().value().equals("Merlin")));
    }
}
