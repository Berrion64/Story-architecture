package epic.infrastructure;

import combat.domain.Combat;
import combat.domain.CreatureParticipant;
import combat.domain.GestionRencontres;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.player.identity.PlayerId;
import epic.domain.recompense.TableRecompenses;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rpg.creature.Gobelin;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class RencontresRemporteesParCombatTest {

    private static final String PARTIE = "g-1";

    private DepotsMemoire depots;
    private RencontresRemporteesParCombat remportees;
    private Hero thorin;
    private Hero eldrin;
    private Partie partie;
    private List<CreatureParticipant> gobelins;
    private Combat combat;

    @BeforeEach
    void setUp() {
        depots = new DepotsMemoire();
        remportees = new RencontresRemporteesParCombat(depots, depots, TableRecompenses.parDefaut());
        thorin = hero("Thorin");
        eldrin = hero("Eldrin");
        partie = new Partie(PARTIE, List.of(thorin.getId().toString(), eldrin.getId().toString()));
        depots.sauver(partie);
        gobelins = List.of(
                new CreatureParticipant(new Gobelin()),
                new CreatureParticipant(new Gobelin()),
                new CreatureParticipant(new Gobelin()));
        combat = combatContre(gobelins);
        partie.associerCombat(GestionRencontres.PATROUILLE_GOBELINE, combat);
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

    private Combat combatContre(List<CreatureParticipant> creatures) {
        List<Participant> participants = new ArrayList<>();
        participants.add(new HerosParticipant(thorin));
        participants.add(new HerosParticipant(eldrin));
        participants.addAll(creatures);
        return new Combat(participants, PARTIE, (partieId, message) -> { }, (nb, faces, bonus) -> 10);
    }

    private void vaincre(List<CreatureParticipant> creatures) {
        creatures.forEach(creature -> creature.recevoirDegats(1000));
        combat.verifierFinCombat();
    }

    @Test
    void givenCombatInProgress_whenLookingForTheEncounter_thenItIsNotWon() {
        assertThat(remportees.trouver(PARTIE, GestionRencontres.PATROUILLE_GOBELINE).isPresent()).isFalse();
    }

    @Test
    void givenHeroesWonTheCombat_whenLookingForTheEncounter_thenItIsWonWithCreaturesExperienceAndLoot() {
        vaincre(gobelins);

        Rencontre rencontre = remportees.trouver(PARTIE, GestionRencontres.PATROUILLE_GOBELINE).get();

        assertThat(rencontre.nom()).isEqualTo("Patrouille gobeline");
        assertThat(rencontre.xpTotal()).isEqualTo(3 * new Gobelin().getExperience());
        assertThat(rencontre.butin()).containsExactly("potion_soin", "dague").inOrder();
    }

    @Test
    void givenCreaturesWonTheCombat_whenLookingForTheEncounter_thenItIsNotWon() {
        thorin.takeDamage(1000);
        eldrin.takeDamage(1000);
        combat.verifierFinCombat();

        assertThat(remportees.trouver(PARTIE, GestionRencontres.PATROUILLE_GOBELINE).isPresent()).isFalse();
    }

    @Test
    void givenHeroesWon_whenLookingForAnotherEncounter_thenItIsNotWon() {
        vaincre(gobelins);

        assertThat(remportees.trouver(PARTIE, GestionRencontres.ANTRE_DU_TROLL).isPresent()).isFalse();
    }

    @Test
    void givenUnknownParty_whenLookingForTheEncounter_thenItIsNotWon() {
        assertThat(remportees.trouver("g-inconnue", GestionRencontres.PATROUILLE_GOBELINE).isPresent()).isFalse();
    }

    @Test
    void givenWonEncounter_whenAnotherCombatReplacesIt_thenTheVictoryIsRemembered() {
        vaincre(gobelins);
        remportees.trouver(PARTIE, GestionRencontres.CAMPEMENT_ORC);
        partie.terminerCombat();
        List<CreatureParticipant> suivants = List.of(new CreatureParticipant(new Gobelin()));
        combat = combatContre(suivants);
        partie.associerCombat(GestionRencontres.CAMPEMENT_ORC, combat);

        assertThat(remportees.trouver(PARTIE, GestionRencontres.PATROUILLE_GOBELINE).isPresent()).isTrue();
        assertThat(remportees.trouver(PARTIE, GestionRencontres.CAMPEMENT_ORC).isPresent()).isFalse();
    }

    @Test
    void givenRecordedVictory_whenLookingForIt_thenItIsReturned() {
        Rencontre rencontre = new Rencontre("r-1", "Embuscade", 120, List.of());

        remportees.enregistrerRencontreRemportee(PARTIE, rencontre);

        assertThat(remportees.trouver(PARTIE, "r-1").get()).isEqualTo(rencontre);
    }
}
