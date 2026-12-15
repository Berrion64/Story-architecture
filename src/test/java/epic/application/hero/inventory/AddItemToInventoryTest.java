package epic.application.hero.inventory;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.inventory.InventoryFullException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.identity.PlayerId;
import epic.equipment.domain.EquipmentNotFoundException;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AddItemToInventoryTest {

    private final CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();
    private HeroRepository heroes;
    private AddItemToInventory addItem;
    private PlayerId owner;
    private Hero thorin;

    @BeforeEach
    void setUp() {
        heroes = new InMemoryHeroRepository();
        addItem = new AddItemToInventory(heroes, new InMemoryEquipmentRepository(), catalogue);
        owner = PlayerId.generate();
        thorin = new HeroFactory(new EquipementInitial(catalogue, new Equipement(RestrictionsClasse.parDefaut())))
                .create(owner, new HeroName("Thorin"), Species.DWARF, HeroClass.WARRIOR,
                        new BaseAbilities(15, 12, 14, 8, 10, 10));
        heroes.add(thorin);
    }

    private Hero add(PlayerId caller, String heroId, String equipmentId) {
        return addItem.execute(new AddItemCommand(caller, heroId, equipmentId));
    }

    @ParameterizedTest
    @ValueSource(strings = {"longsword", "axe", "mace", "dagger", "bow", "staff",
            "leather-armor", "chain-mail", "healing-potion"})
    void givenCatalogEquipment_whenAdding_thenHeroOwnsIt(String equipmentId) {
        Hero updated = add(owner, thorin.getId().toString(), equipmentId);

        assertThat(updated.nombreObjets()).isEqualTo(3);
        assertThat(heroes.findById(thorin.getId()).orElseThrow().nombreObjets()).isEqualTo(3);
    }

    @Test
    void givenUnknownEquipment_whenAdding_thenEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> add(owner, thorin.getId().toString(), "fireball"));
    }

    @Test
    void givenFullInventory_whenAdding_thenInventoryFull() {
        for (int count = 0; count < 8; count++) {
            add(owner, thorin.getId().toString(), "dagger");
        }

        assertThrows(InventoryFullException.class, () -> add(owner, thorin.getId().toString(), "axe"));
    }

    @Test
    void givenAnotherPlayersHero_whenAdding_thenForbidden() {
        assertThrows(ForbiddenActionException.class,
                () -> add(PlayerId.generate(), thorin.getId().toString(), "axe"));
    }

    @Test
    void givenUnknownHero_whenAdding_thenHeroNotFound() {
        assertThrows(HeroNotFoundException.class, () -> add(owner, UUID.randomUUID().toString(), "axe"));
    }
}
