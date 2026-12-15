package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.GestionProgression;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
import epic.application.inventaire.ActionsHorsCombat;
import epic.application.inventaire.CommandeObjet;
import epic.application.inventaire.EquiperObjet;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.heros.*;
import epic.domain.journal.Evenement;
import epic.domain.journal.Page;
import epic.domain.journal.Pagination;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JournalPartageTest {

    private static final Instant MAINTENANT =
            Instant.parse("2026-01-01T12:00:00Z");

    private Stockage stockage;
    private HeroRepository heroes;
    private Hero hero;
    private HerosParticipant participant;
    private Partie partie;
    private Equipement equipement;

    @BeforeEach
    void preparer() {
        stockage = Stockage.enMemoire(
                Clock.fixed(MAINTENANT, ZoneOffset.UTC)
        );

        heroes = new InMemoryHeroRepository();

        equipement = new Equipement(
                RestrictionsClasse.parDefaut()
        );

        HeroFactory factory = new HeroFactory(
                new EquipementInitial(
                        stockage.catalogue(),
                        equipement
                )
        );

        hero = factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        heroes.add(hero);

        participant = new HerosParticipant(hero);

        partie = new Partie(
                "partie-1",
                List.of(hero.getId().toString())
        );

        stockage.depots().sauver(partie);
    }

    private void equiperHache() {
        Objet hache = stockage.catalogue().creer("hache");

        hero.ajouterObjet(hache);

        ActionsHorsCombat horsCombat =
                new ActionsHorsCombat(
                        stockage.depots(),
                        stockage.journal()
                );

        EquiperObjet equiper = new EquiperObjet(
                heroes,
                horsCombat,
                equipement
        );

        equiper.executer(
                new CommandeObjet(
                        hero.getId().toString(),
                        hache.id()
                )
        );
    }

    private void remporterCombat() {
        Participant creature = mock(Participant.class);

        when(creature.getId())
                .thenReturn("creature-1");

        when(creature.getEquipe())
                .thenReturn(EquipeCombat.CREATURES);

        when(creature.estCapableDeCombattre())
                .thenReturn(true);

        Combat combat = new Combat(
                List.of(participant, creature),
                partie.getId(),
                stockage.journal()
        );

        partie.associerCombat(combat);

        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertFalse(partie.estEnCombat());
    }

    private void distribuerExperience() {
        GestionProgression progression =
                new GestionProgression(
                        partie.getId(),
                        stockage.journal()
                );

        progression.distribuerXP(
                List.of(participant),
                150
        );
    }

    private List<Evenement> evenements() {
        return stockage.journal()
                .consulter(
                        partie.getId(),
                        new Pagination(0, 100)
                )
                .elements();
    }

    private List<String> messages() {
        return evenements().stream()
                .map(Evenement::message)
                .toList();
    }

    @Test
    void combatUtiliseJournalPartage() {
        remporterCombat();

        assertEquals(
                List.of("Victoire de l'équipe des héros."),
                messages()
        );
    }

    @Test
    void progressionUtiliseJournalPartage() {
        distribuerExperience();

        assertEquals(
                List.of("Aria reçoit 150 XP."),
                messages()
        );
    }

    @Test
    void inventaireUtiliseJournalPartage() {
        equiperHache();

        assertEquals(1, messages().size());

        assertTrue(
                messages().getFirst().contains("Aria équipe")
        );

        assertTrue(
                messages().getFirst().contains("Hache")
        );
    }

    @Test
    void modulesPartagentOrdreDesEvenements() {
        equiperHache();
        remporterCombat();
        distribuerExperience();

        List<Evenement> resultat = evenements();

        assertEquals(3, resultat.size());

        assertTrue(
                resultat.get(0).message().contains("Hache")
        );

        assertEquals(
                "Victoire de l'équipe des héros.",
                resultat.get(1).message()
        );

        assertEquals(
                "Aria reçoit 150 XP.",
                resultat.get(2).message()
        );

        assertEquals(
                List.of(1, 2, 3),
                resultat.stream()
                        .map(Evenement::numero)
                        .toList()
        );

        assertTrue(
                resultat.stream().allMatch(
                        e -> e.horodatage().equals(MAINTENANT)
                )
        );
    }

    @Test
    void journauxDesPartiesRestentIsoles() {
        remporterCombat();

        stockage.journal().logEvenement(
                "partie-2",
                "Autre événement."
        );

        assertEquals(
                List.of("Victoire de l'équipe des héros."),
                messages()
        );

        Page<Evenement> autrePage =
                stockage.journal().consulter(
                        "partie-2",
                        new Pagination(0, 100)
                );

        assertEquals(1, autrePage.totalElements());

        assertEquals(
                "Autre événement.",
                autrePage.elements().getFirst().message()
        );

        assertEquals(
                1,
                autrePage.elements().getFirst().numero()
        );
    }

    @Test
    void paginationInclutTousLesModules() {
        equiperHache();
        remporterCombat();
        distribuerExperience();

        Page<Evenement> premierePage =
                stockage.journal().consulter(
                        partie.getId(),
                        new Pagination(0, 2)
                );

        Page<Evenement> deuxiemePage =
                stockage.journal().consulter(
                        partie.getId(),
                        new Pagination(1, 2)
                );

        assertEquals(3, premierePage.totalElements());
        assertEquals(2, premierePage.totalPages());
        assertEquals(2, premierePage.elements().size());

        assertEquals(1, deuxiemePage.elements().size());

        assertEquals(
                "Aria reçoit 150 XP.",
                deuxiemePage.elements().getFirst().message()
        );
    }
}