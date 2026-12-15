package epic.domain.hero.entity;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.inventory.InventoryFullException;
import epic.domain.hero.species.Species;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroInventoryAdditionTest {

    private final CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();
    private Hero thorin;

    @BeforeEach
    void setUp() {
        thorin = new HeroFactory(new EquipementInitial(catalogue, new Equipement(RestrictionsClasse.parDefaut())))
                .create(PlayerId.generate(), new HeroName("Thorin"), Species.DWARF, HeroClass.WARRIOR,
                        new BaseAbilities(15, 12, 14, 8, 10, 10));
    }

    @Test
    void givenHero_whenAddingItem_thenItIsInInventoryButNotEquipped() {
        thorin.addToInventory(catalogue.creer("hache"));

        assertThat(thorin.nombreObjets()).isEqualTo(3);
        assertThat(thorin.armeEquipee().orElseThrow().cle()).isEqualTo("epee_longue");
    }

    @Test
    void givenHero_whenAddingSameItemTwice_thenBothCopiesAreKept() {
        thorin.addToInventory(catalogue.creer("potion_soin"));
        thorin.addToInventory(catalogue.creer("potion_soin"));

        assertThat(thorin.objets().stream().filter(objet -> objet.cle().equals("potion_soin")).count())
                .isEqualTo(2);
    }

    @Test
    void givenEquippedItemsCount_whenFillingInventory_thenTenthItemIsAcceptedAndEleventhRefused() {
        for (int count = 0; count < 8; count++) {
            thorin.addToInventory(catalogue.creer("dague"));
        }

        assertThat(thorin.nombreObjets()).isEqualTo(10);
        assertThrows(InventoryFullException.class, () -> thorin.addToInventory(catalogue.creer("dague")));
        assertThat(thorin.nombreObjets()).isEqualTo(10);
    }

    @Test
    void givenItemTheClassCannotUse_whenAdding_thenHeroMayOwnIt() {
        thorin.addToInventory(catalogue.creer("arc"));

        assertThat(thorin.objets().stream().anyMatch(objet -> objet.cle().equals("arc"))).isTrue();
    }
}
