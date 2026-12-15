package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
import epic.application.repos.EffectuerRepos;
import epic.application.repos.EtatReposOutput;
import epic.domain.erreur.ActionInterditeEnCombatException;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.heros.HerosIntrouvableException;
import epic.domain.journal.Pagination;
import epic.domain.partie.Partie;
import epic.domain.partie.PartieTermineeException;
import epic.domain.partie.PartieIntrouvableException;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rpg.effet.EffetTemporaire;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReposHeroTest {

    private Stockage stockage;
    private HeroRepository heroes;
    private Hero guerrier;
    private Hero mage;
    private Partie partie;
    private EffectuerRepos repos;

    @BeforeEach
    void preparer() {
        stockage = Stockage.enMemoire(Clock.systemUTC());
        heroes = new InMemoryHeroRepository();

        HeroFactory factory = new HeroFactory();

        guerrier = factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        mage = factory.create(
                PlayerId.generate(),
                new HeroName("Eldrin"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 14, 12, 16, 10, 10)
        );

        heroes.add(guerrier);
        heroes.add(mage);

        partie = new Partie(
                "partie-1",
                List.of(
                        guerrier.getId().toString(),
                        mage.getId().toString()
                )
        );

        stockage.depots().sauver(partie);

        repos = new EffectuerRepos(
                stockage.depots(),
                heroes,
                stockage.journal()
        );

        guerrier.takeDamage(5);
        mage.takeDamage(mage.getHitPoints().max());
        mage.spendMagic(4);
    }

    @Test
    void restaureLesPointsDeVieDuGroupe() {
        repos.executer(partie.getId());

        assertEquals(
                guerrier.getHitPoints().max(),
                guerrier.getHitPoints().current()
        );

        assertEquals(
                mage.getHitPoints().max(),
                mage.getHitPoints().current()
        );

        assertFalse(mage.isIncapacitated());
    }

    @Test
    void restaureLesPointsDeMagie() {
        repos.executer(partie.getId());

        assertEquals(
                mage.getMagicPoints().max(),
                mage.getMagicPoints().current()
        );
    }

    @Test
    void retourneEtatDesVeritablesHeros() {
        List<EtatReposOutput> resultat =
                repos.executer(partie.getId());

        assertEquals(2, resultat.size());

        assertEquals(
                new EtatReposOutput(
                        guerrier.getId().toString(),
                        "Aria",
                        guerrier.getHitPoints().max(),
                        guerrier.getMagicPoints().max()
                ),
                resultat.get(0)
        );

        assertEquals(
                new EtatReposOutput(
                        mage.getId().toString(),
                        "Eldrin",
                        mage.getHitPoints().max(),
                        mage.getMagicPoints().max()
                ),
                resultat.get(1)
        );
    }

    @Test
    void journaliseLeReposDuGroupe() {
        repos.executer(partie.getId());

        var evenements = stockage.journal()
                .consulter(
                        partie.getId(),
                        new Pagination(0, 100)
                )
                .elements();

        assertEquals(1, evenements.size());

        assertTrue(
                evenements.getFirst().message()
                        .contains("Le groupe prend un repos")
        );
    }

    @Test
    void interditReposPendantCombatReel() {
        HerosParticipant participantGuerrier =
                new HerosParticipant(guerrier);

        HerosParticipant participantMage =
                new HerosParticipant(mage);

        Participant creature = creerCreature();

        associerCombat(
                participantGuerrier,
                participantMage,
                creature
        );

        int pvAvant = guerrier.getHitPoints().current();
        int pmAvant = mage.getMagicPoints().current();

        assertThrows(
                ActionInterditeEnCombatException.class,
                () -> repos.executer(partie.getId())
        );

        assertEquals(
                pvAvant,
                guerrier.getHitPoints().current()
        );

        assertEquals(
                pmAvant,
                mage.getMagicPoints().current()
        );

        assertTrue(mage.isIncapacitated());

        assertEquals(
                0,
                stockage.journal()
                        .consulter(
                                partie.getId(),
                                new Pagination(0, 100)
                        )
                        .totalElements()
        );
    }

    @Test
    void retireLesEffetsApresCombat() {
        HerosParticipant participantGuerrier =
                new HerosParticipant(guerrier);

        HerosParticipant participantMage =
                new HerosParticipant(mage);

        EffetTemporaire effet = mock(EffetTemporaire.class);

        when(effet.modifierCA()).thenReturn(1);

        participantGuerrier.ajouterEffet(effet);

        assertEquals(
                1,
                participantGuerrier.getBonusCAMagique()
        );

        Participant creature = creerCreature();

        Combat combat = associerCombat(
                participantGuerrier,
                participantMage,
                creature
        );

        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertFalse(partie.estEnCombat());

        repos.executer(partie.getId());

        assertTrue(
                participantGuerrier.getEffetsActifs()
                        .isEmpty()
        );

        assertEquals(
                0,
                participantGuerrier.getBonusCAMagique()
        );

        assertEquals(
                guerrier.classeArmureBase(),
                participantGuerrier.getClasseArmure()
        );
    }

    @Test
    void interditReposDansPartieTerminee() {
        partie.terminer();

        assertThrows(
                PartieTermineeException.class,
                () -> repos.executer(partie.getId())
        );

        assertTrue(mage.isIncapacitated());
    }

    @Test
    void refusePartieInconnue() {
        assertThrows(
                PartieIntrouvableException.class,
                () -> repos.executer("inconnue")
        );
    }

    @Test
    void neRestaurePersonneSiUnHerosEstIntrouvable() {
        Partie groupeInvalide = new Partie(
                "partie-invalide",
                List.of(
                        guerrier.getId().toString(),
                        "heros-inconnu"
                )
        );

        stockage.depots().sauver(groupeInvalide);

        int pvAvant = guerrier.getHitPoints().current();

        assertThrows(
                HerosIntrouvableException.class,
                () -> repos.executer(groupeInvalide.getId())
        );

        assertEquals(
                pvAvant,
                guerrier.getHitPoints().current()
        );
    }

    private Participant creerCreature() {
        Participant creature = mock(Participant.class);

        when(creature.getId())
                .thenReturn("creature-1");

        when(creature.getEquipe())
                .thenReturn(EquipeCombat.CREATURES);

        when(creature.estCapableDeCombattre())
                .thenReturn(true);

        return creature;
    }

    private Combat associerCombat(
            HerosParticipant participantGuerrier,
            HerosParticipant participantMage,
            Participant creature
    ) {
        Combat combat = new Combat(
                List.of(
                        participantGuerrier,
                        participantMage,
                        creature
                ),
                partie.getId(),
                stockage.journal()
        );

        partie.associerCombat(combat);

        return combat;
    }
}