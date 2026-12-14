package epic.application.recompense;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.heros.HerosIntrouvableException;
import epic.domain.journal.Pagination;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.player.identity.PlayerId;
import epic.domain.progression.ServiceProgression;
import epic.domain.recompense.EnregistrementRecompenses;
import epic.domain.recompense.HerosHorsGroupeException;
import epic.domain.recompense.RecompenseDejaRecupereeException;
import epic.domain.recompense.RencontreNonRemporteeException;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class RewardsWithHeroesTest {

    private static final String PARTIE = "p-1";
    private static final String RENCONTRE = "r-1";

    private Stockage stockage;
    private InMemoryHeroRepository heroes;
    private Hero thorin;
    private Hero eldrin;
    private Hero outsider;
    private RecupererRecompenses recuperer;
    private AttribuerButin attribuer;

    @BeforeEach
    void setUp() {
        stockage = Stockage.enMemoire(Clock.systemUTC());
        heroes = new InMemoryHeroRepository();
        thorin = hero("Thorin");
        eldrin = hero("Eldrin");
        outsider = hero("Mira");
        heroes.add(thorin);
        heroes.add(eldrin);
        heroes.add(outsider);
        stockage.depots().sauver(new Partie(PARTIE,
                List.of(thorin.getId().toString(), eldrin.getId().toString())));
        stockage.depots().enregistrerRencontreRemportee(PARTIE,
                new Rencontre(RENCONTRE, "Patrouille gobeline", 600, List.of("potion_soin", "dague")));
        recuperer = new RecupererRecompenses(
                stockage.depots(),
                heroes,
                stockage.depots(),
                new EnregistrementRecompenses(stockage.catalogue(), stockage.registre()),
                new ServiceProgression(),
                stockage.journal());
        attribuer = new AttribuerButin(stockage.depots(), heroes, stockage.registre(), stockage.journal());
    }

    private Hero hero(String name) {
        return new HeroFactory().create(
                PlayerId.generate(),
                new HeroName(name),
                Species.ELF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 16, 8, 10, 10)
        );
    }

    @Test
    void givenWonEncounter_whenCollectingRewards_thenExperienceIsSharedBetweenGroupHeroes() {
        RecompensesOutput output = recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));

        assertThat(output.experience()).hasSize(2);
        assertThat(output.experience().get(0).xpGagne()).isEqualTo(300);
        assertThat(thorin.getExperience()).isEqualTo(300);
        assertThat(thorin.getLevel()).isEqualTo(2);
        assertThat(eldrin.getLevel()).isEqualTo(2);
        assertThat(outsider.getExperience()).isEqualTo(0);
    }

    @Test
    void givenWonEncounter_whenCollectingRewards_thenLootWaitsForAnAttribution() {
        RecompensesOutput output = recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));

        assertThat(output.butin()).hasSize(2);
        assertThat(stockage.registre().butinEnAttente(PARTIE)).hasSize(2);
    }

    @Test
    void givenRewardsAlreadyCollected_whenCollectingAgain_thenRefused() {
        recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));

        Assertions.assertThrows(RecompenseDejaRecupereeException.class,
                () -> recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE)));
        assertThat(thorin.getExperience()).isEqualTo(300);
    }

    @Test
    void givenEncounterNotWon_whenCollectingRewards_thenRefused() {
        Assertions.assertThrows(RencontreNonRemporteeException.class,
                () -> recuperer.executer(new RecupererRecompensesCommande(PARTIE, "r-9")));
    }

    @Test
    void givenCollectedRewards_whenCollecting_thenTheJournalMentionsExperienceAndLevel() {
        recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));

        List<String> messages = stockage.journal().consulter(PARTIE, new Pagination(0, 50))
                .elements().stream().map(evenement -> evenement.message()).toList();

        assertThat(messages).contains("Thorin gagne 300 XP");
        assertThat(messages).contains("Thorin passe au niveau 2 (+9 PV max)");
    }

    @Test
    void givenPendingLoot_whenAttributedToGroupHero_thenItJoinsItsInventory() {
        RecompensesOutput output = recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));
        String butinId = output.butin().get(0).id();
        int objetsAvant = eldrin.nombreObjets();

        attribuer.executer(new AttribuerButinCommande(PARTIE, butinId, eldrin.getId().toString()));

        assertThat(eldrin.nombreObjets()).isEqualTo(objetsAvant + 1);
        assertThat(stockage.registre().butinEnAttente(PARTIE)).hasSize(1);
    }

    @Test
    void givenHeroOutsideTheGroup_whenAttributingLoot_thenRefusedAndLootStaysPending() {
        RecompensesOutput output = recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));
        String butinId = output.butin().get(0).id();

        Assertions.assertThrows(HerosHorsGroupeException.class,
                () -> attribuer.executer(new AttribuerButinCommande(PARTIE, butinId, outsider.getId().toString())));
        assertThat(stockage.registre().butinEnAttente(PARTIE)).hasSize(2);
    }

    @Test
    void givenUnknownHero_whenAttributingLoot_thenHeroNotFound() {
        RecompensesOutput output = recuperer.executer(new RecupererRecompensesCommande(PARTIE, RENCONTRE));
        String butinId = output.butin().get(0).id();

        Assertions.assertThrows(HerosIntrouvableException.class,
                () -> attribuer.executer(new AttribuerButinCommande(PARTIE, butinId, "inconnu")));
    }
}
