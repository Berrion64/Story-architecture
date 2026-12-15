package epic.domain.hero.entity;

import epic.domain.des.Des;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.inventory.ItemNotInInventoryException;
import epic.domain.hero.inventory.ItemNotUsableException;
import epic.domain.hero.species.Species;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroPotionTest {

    private final CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();
    private Hero thorin;

    @BeforeEach
    void setUp() {
        thorin = new HeroFactory(new EquipementInitial(catalogue, new Equipement(RestrictionsClasse.parDefaut())))
                .create(PlayerId.generate(), new HeroName("Thorin"), Species.DWARF, HeroClass.WARRIOR,
                        new BaseAbilities(15, 12, 14, 8, 10, 10));
    }

    private static Des rolls(int first, int second) {
        return (nb, faces, bonus) -> new Des.ResultatDe(first + second + bonus, List.of(first, second), bonus);
    }

    @Test
    void givenWoundedHeroWithPotion_whenDrinking_thenHealsTwoDiceFourPlusTwo() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        thorin.takeDamage(8);

        int healed = thorin.drinkPotion("potion_soin", rolls(1, 3));

        assertThat(healed).isEqualTo(6);
        assertThat(thorin.getHitPoints().current()).isEqualTo(13);
    }

    @Test
    void givenSlightlyWoundedHero_whenDrinking_thenHealingStopsAtMaximumAndReportsRealHealing() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        thorin.takeDamage(2);

        int healed = thorin.drinkPotion("potion_soin", rolls(4, 4));

        assertThat(healed).isEqualTo(2);
        assertThat(thorin.getHitPoints().current()).isEqualTo(thorin.getHitPoints().max());
    }

    @Test
    void givenHeroAtFullHealth_whenDrinking_thenPotionIsStillConsumed() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));

        int healed = thorin.drinkPotion("potion_soin", rolls(2, 2));

        assertThat(healed).isEqualTo(0);
        assertThat(thorin.nombreObjets()).isEqualTo(2);
    }

    @Test
    void givenTwoPotions_whenDrinkingOne_thenOnlyOneIsRemoved() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        thorin.ajouterObjet(catalogue.creer("potion_soin"));

        thorin.drinkPotion("potion_soin", rolls(1, 1));

        assertThat(thorin.objets().stream().filter(objet -> objet.cle().equals("potion_soin")).count())
                .isEqualTo(1);
    }

    @Test
    void givenHeroWithoutPotion_whenDrinking_thenItemNotInInventory() {
        assertThrows(ItemNotInInventoryException.class, () -> thorin.drinkPotion("potion_soin", rolls(1, 1)));
    }

    @Test
    void givenOwnedWeapon_whenDrinkingIt_thenItemNotUsable() {
        assertThrows(ItemNotUsableException.class, () -> thorin.drinkPotion("epee_longue", rolls(1, 1)));
    }
}
