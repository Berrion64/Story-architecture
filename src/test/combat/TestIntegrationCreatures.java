package test.combat;

import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Classe;
import com.rpg.domaine.heros.Espece;
import com.rpg.domaine.heros.Heros;
import combat.domain.*;
import rpg.creature.Gobelin;

import java.util.List;

public final class TestIntegrationCreatures {
    public static void main(String[] args) {
        HerosParticipant heros = new HerosParticipant(new Heros(
                "Aria", Espece.HUMAIN, Classe.GUERRIER,
                new Caracteristiques(14, 12, 14, 10, 10, 10)));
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

        System.out.println("Intégration créatures réussie : initiative, attaque du héros, ciblage IA et attaque du gobelin.");
    }
}
