package epic.application.hero.item;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.des.Des;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.inventory.HeroOutOfCombatException;
import epic.domain.hero.inventory.ItemNotInInventoryException;
import epic.domain.hero.inventory.ItemNotUsableException;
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

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UseItemTest {

    private final CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();
    private final Set<HeroId> eliminated = new HashSet<>();
    private final Des dice = (nb, faces, bonus) -> new Des.ResultatDe(4 + bonus, List.of(1, 3), bonus);
    private HeroRepository heroes;
    private UseItem useItem;
    private PlayerId owner;
    private Hero thorin;

    @BeforeEach
    void setUp() {
        heroes = new InMemoryHeroRepository();
        useItem = new UseItem(heroes, new InMemoryEquipmentRepository(), eliminated::contains, dice);
        owner = PlayerId.generate();
        thorin = new HeroFactory(new EquipementInitial(catalogue, new Equipement(RestrictionsClasse.parDefaut())))
                .create(owner, new HeroName("Thorin"), Species.DWARF, HeroClass.WARRIOR,
                        new BaseAbilities(15, 12, 14, 8, 10, 10));
        heroes.add(thorin);
    }

    private ItemUseOutput use(PlayerId caller, String heroId, String equipmentId) {
        return useItem.execute(new UseItemCommand(caller, heroId, equipmentId));
    }

    private String thorinId() {
        return thorin.getId().toString();
    }

    @Test
    void givenWoundedHeroWithPotion_whenUsingIt_thenReportsHealingAndHitPoints() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        thorin.takeDamage(8);

        ItemUseOutput output = use(owner, thorinId(), "healing-potion");

        assertThat(output).isEqualTo(new ItemUseOutput("healing-potion", 6, 13, 15));
        assertThat(heroes.findById(thorin.getId()).orElseThrow().nombreObjets()).isEqualTo(2);
    }

    @Test
    void givenHeroWithoutPotion_whenUsingIt_thenItemNotInInventory() {
        assertThrows(ItemNotInInventoryException.class, () -> use(owner, thorinId(), "healing-potion"));
    }

    @Test
    void givenWeapon_whenUsingIt_thenItemNotUsable() {
        assertThrows(ItemNotUsableException.class, () -> use(owner, thorinId(), "longsword"));
    }

    @Test
    void givenArmor_whenUsingIt_thenItemNotUsable() {
        assertThrows(ItemNotUsableException.class, () -> use(owner, thorinId(), "chain-mail"));
    }

    @Test
    void givenUnknownEquipment_whenUsingIt_thenEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> use(owner, thorinId(), "elixir"));
    }

    @Test
    void givenHeroEliminatedFromGameInProgress_whenUsingPotion_thenOutOfCombatAndPotionKept() {
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        eliminated.add(thorin.getId());

        assertThrows(HeroOutOfCombatException.class, () -> use(owner, thorinId(), "healing-potion"));
        assertThat(thorin.nombreObjets()).isEqualTo(3);
    }

    @Test
    void givenAnotherPlayersHero_whenUsingPotion_thenForbidden() {
        assertThrows(ForbiddenActionException.class, () -> use(PlayerId.generate(), thorinId(), "healing-potion"));
    }

    @Test
    void givenUnknownHero_whenUsingPotion_thenHeroNotFound() {
        assertThrows(HeroNotFoundException.class,
                () -> use(owner, UUID.randomUUID().toString(), "healing-potion"));
        assertThrows(HeroNotFoundException.class, () -> use(owner, "pas-un-id", "healing-potion"));
    }
}
