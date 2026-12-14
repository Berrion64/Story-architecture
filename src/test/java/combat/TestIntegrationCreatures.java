package combat;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import combat.domain.*;
import rpg.creature.Gobelin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public final class TestIntegrationCreatures {
    @Test
    void testerIntegrationCreatures() {
        Hero herosDomaine = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 12, 14, 10, 10, 10)
        );

        HerosParticipant heros = new HerosParticipant(herosDomaine);
        CreatureParticipant gobelin = new CreatureParticipant(new Gobelin());

        Combat combat = new Combat(List.of(heros, gobelin));
        // Résultats déterministes : initiative héros en tête, attaques qui touchent,
        // mais dégâts assez faibles pour que le gobelin puisse prendre son tour.
        LanceurDeDes desDeterministes = (nb, faces, bonus) -> {
            if (faces == 20) {
                if (bonus == heros.getBonusInitiative()) return 20;
                if (bonus == gobelin.getBonusInitiative()) return 1;
                return 15;
            }
            return nb + bonus;
        };
        combat.configurerAttaque(new SystemeAttaque(desDeterministes), 0, 1, 6, 0);
        combat.initialiserOrdreInitiative(new CalculateurInitiative(desDeterministes));

        if (combat.getParticipantActif() != heros) {
            throw new AssertionError("Le héros devait jouer en premier dans ce test déterministe.");
        }
        combat.executerActionPrincipale(heros.getId(), new ActionCombat(ActionType.ATTAQUER, gobelin.getId()));
        if (gobelin.getPointsDeVieActuels() >= 7) {
            throw new AssertionError("L'attaque du héros devait infliger des dégâts au gobelin.");
        }

        combat.passerAuTourSuivant();
        if (combat.getParticipantActif() != gobelin) {
            throw new AssertionError("Le gobelin devait jouer après le héros.");
        }
        int pvAvant = heros.getPointsDeVieActuels();
        combat.executerActionPrincipale(gobelin.getId(), new ActionCombat(ActionType.ATTAQUER, null));
        if (heros.getPointsDeVieActuels() >= pvAvant) {
            throw new AssertionError("Le gobelin devait choisir une cible et l'attaquer.");
        }


    }
}
