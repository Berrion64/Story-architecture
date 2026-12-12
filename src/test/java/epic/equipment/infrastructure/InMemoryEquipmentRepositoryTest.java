package epic.equipment.infrastructure;

import epic.equipment.domain.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryEquipmentRepositoryTest {

    private EquipmentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEquipmentRepository();
    }

    @Test
    void givenRepository_whenFindingAll_thenReturnsNineEquipment() {
        List<Equipment> equipment = repository.findAll();

        assertThat(equipment).hasSize(9);
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsSixWeapons() {
        List<Equipment> weapons = repository.findAll().stream()
                .filter(equipment -> equipment.type() == EquipmentType.WEAPON)
                .toList();

        assertThat(weapons).hasSize(6);
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsTwoArmors() {
        List<Equipment> armors = repository.findAll().stream()
                .filter(equipment -> equipment.type() == EquipmentType.ARMOR)
                .toList();

        assertThat(armors).hasSize(2);
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsOnePotion() {
        List<Equipment> potions = repository.findAll().stream()
                .filter(equipment -> equipment.type() == EquipmentType.POTION)
                .toList();

        assertThat(potions).hasSize(1);
    }

    @Test
    void givenRepository_whenFindingAll_thenIdentifiersAreUnique() {
        List<EquipmentId> identifiers = repository.findAll().stream()
                .map(Equipment::id)
                .toList();

        assertThat(identifiers).containsNoDuplicates();
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsExpectedWeapons() {
        List<Equipment> equipment = repository.findAll();

        assertThat(equipment).containsAtLeast(
                new Weapon(
                        new EquipmentId("longsword"),
                        "Épée longue",
                        "1d8",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("axe"),
                        "Hache",
                        "1d10",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("mace"),
                        "Masse",
                        "1d6",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("dagger"),
                        "Dague",
                        "1d4",
                        Ability.DEXTERITY
                ),
                new Weapon(
                        new EquipmentId("bow"),
                        "Arc",
                        "1d8",
                        Ability.DEXTERITY
                ),
                new Weapon(
                        new EquipmentId("staff"),
                        "Bâton",
                        "1d6",
                        Ability.STRENGTH
                )
        );
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsExpectedArmors() {
        List<Equipment> equipment = repository.findAll();

        assertThat(equipment).containsAtLeast(
                new Armor(
                        new EquipmentId("leather-armor"),
                        "Armure de cuir",
                        ArmorCategory.LIGHT,
                        11,
                        Ability.DEXTERITY
                ),
                new Armor(
                        new EquipmentId("chain-mail"),
                        "Armure de mailles",
                        ArmorCategory.HEAVY,
                        16,
                        null
                )
        );
    }

    @Test
    void givenRepository_whenFindingAll_thenContainsExpectedPotion() {
        List<Equipment> equipment = repository.findAll();

        assertThat(equipment).contains(
                new Potion(
                        new EquipmentId("healing-potion"),
                        "Potion de soin",
                        "2d4 + 2"
                )
        );
    }

    @Test
    void givenRepository_whenFindingAll_thenDoesNotContainFists() {
        List<String> identifiers = repository.findAll().stream()
                .map(equipment -> equipment.id().value())
                .toList();

        assertThat(identifiers).doesNotContain("fists");
    }

    @Test
    void givenCatalog_whenAddingEquipment_thenThrowsException() {
        List<Equipment> equipment = repository.findAll();

        Equipment newEquipment = new Weapon(
                new EquipmentId("new-sword"),
                "Nouvelle épée",
                "1d8",
                Ability.STRENGTH
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> equipment.add(newEquipment)
        );
    }

    @Test
    void givenCatalog_whenRemovingEquipment_thenThrowsException() {
        List<Equipment> equipment = repository.findAll();

        assertThrows(
                UnsupportedOperationException.class,
                () -> equipment.remove(0)
        );
    }

    @Test
    void givenCatalog_whenReplacingEquipment_thenThrowsException() {
        List<Equipment> equipment = repository.findAll();

        Equipment replacement = new Weapon(
                new EquipmentId("new-sword"),
                "Nouvelle épée",
                "1d8",
                Ability.STRENGTH
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> equipment.set(0, replacement)
        );
    }

    @Test
    void givenTwoRepositories_whenFindingAll_thenReturnSameCatalog() {
        EquipmentRepository anotherRepository =
                new InMemoryEquipmentRepository();

        assertThat(repository.findAll())
                .containsExactlyElementsIn(anotherRepository.findAll());
    }

    @Test
    void givenExistingWeaponId_whenFindingById_thenReturnsWeapon() {
        EquipmentId id = new EquipmentId("longsword");

        Optional<Equipment> result = repository.findById(id);

        assertThat(result.isPresent()).isTrue();
        assertThat(result.orElseThrow()).isEqualTo(
                new Weapon(
                        id,
                        "Épée longue",
                        "1d8",
                        Ability.STRENGTH
                )
        );
    }

    @Test
    void givenExistingLightArmorId_whenFindingById_thenReturnsLightArmor() {
        EquipmentId id = new EquipmentId("leather-armor");

        Optional<Equipment> result = repository.findById(id);

        assertThat(result.isPresent()).isTrue();
        assertThat(result.orElseThrow()).isEqualTo(
                new Armor(
                        id,
                        "Armure de cuir",
                        ArmorCategory.LIGHT,
                        11,
                        Ability.DEXTERITY
                )
        );
    }

    @Test
    void givenExistingHeavyArmorId_whenFindingById_thenReturnsHeavyArmor() {
        EquipmentId id = new EquipmentId("chain-mail");

        Optional<Equipment> result = repository.findById(id);

        assertThat(result.isPresent()).isTrue();
        assertThat(result.orElseThrow()).isEqualTo(
                new Armor(
                        id,
                        "Armure de mailles",
                        ArmorCategory.HEAVY,
                        16,
                        null
                )
        );
    }

    @Test
    void givenExistingPotionId_whenFindingById_thenReturnsPotion() {
        EquipmentId id = new EquipmentId("healing-potion");

        Optional<Equipment> result = repository.findById(id);

        assertThat(result.isPresent()).isTrue();
        assertThat(result.orElseThrow()).isEqualTo(
                new Potion(
                        id,
                        "Potion de soin",
                        "2d4 + 2"
                )
        );
    }

    @Test
    void givenUnknownEquipmentId_whenFindingById_thenReturnsEmpty() {
        EquipmentId id = new EquipmentId("unknown-equipment");

        Optional<Equipment> result = repository.findById(id);

        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    void givenCatalog_whenFindingEachEquipmentById_thenReturnsExpectedEquipment() {
        for (Equipment equipment : repository.findAll()) {
            Optional<Equipment> result = repository.findById(equipment.id());

            assertThat(result.isPresent()).isTrue();
            assertThat(result.orElseThrow()).isEqualTo(equipment);
        }
    }
}
