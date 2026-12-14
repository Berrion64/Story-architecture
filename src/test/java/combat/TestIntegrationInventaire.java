package combat;

import combat.domain.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class TestIntegrationInventaire {
    @Test
    void testerPotionConsommeeEtSoinsAppliques() {
        HerosInventaire heros = new HerosInventaire("h1", "Héros", 10, 10);
        ObjetInventaire potion = GestionInventaire.ajouter(heros, "potion_soin");
        ParticipantTest monstre = new ParticipantTest("m1", "Monstre", 0, EquipeCombat.CREATURES);
        Combat combat = creerCombat(heros, monstre);

        ResultatAction resultat = combat.executerActionPrincipale("h1", new ActionCombat(ActionType.POTION, potion.getId()));
        verifier(resultat.estReussie(), "La potion aurait dû être utilisée.");
        verifier(heros.getPointsDeVieActuels() > 10, "La potion aurait dû rendre des PV.");
        verifier(heros.getInventaire().isEmpty(), "La potion devrait être retirée de l'inventaire.");
        verifier(combat.getEvenements().stream().anyMatch(e -> e.contains("utilise Potion de soin")), "L'événement devrait être journalisé.");
    }

    @Test
    void testerChangementArme() {
        HerosInventaire heros = new HerosInventaire("h2", "Héros", 20, 10);
        ObjetInventaire epee = GestionInventaire.ajouter(heros, "epee_longue");
        ParticipantTest monstre = new ParticipantTest("m2", "Monstre", 0, EquipeCombat.CREATURES);
        Combat combat = creerCombat(heros, monstre);

        ResultatAction resultat = combat.executerActionPrincipale("h2", new ActionCombat(ActionType.CHANGER_ARME, epee.getId()));
        verifier(resultat.estReussie(), "Le changement d'arme aurait dû réussir.");
        verifier(epee.getId().equals(heros.getArmeEquipeeId()), "L'épée devrait être équipée.");
        verifier(combat.getEvenements().stream().anyMatch(e -> e.contains("équipe Épée longue")), "Le changement devrait être journalisé.");
    }

    @Test
    void testerLimiteInventaire() {
        HerosInventaire heros =
                new HerosInventaire("h3", "Héros", 20, 10);

        for (int i = 0; i < GestionInventaire.MAX_INVENTAIRE; i++) {
            GestionInventaire.ajouter(heros, "potion_soin");
        }

        assertEquals(10, heros.getInventaire().size());

        assertThrows(IllegalStateException.class,
                () -> GestionInventaire.ajouter(heros, "dague"));

        assertEquals(10, heros.getInventaire().size());
    }

    private static Combat creerCombat(Participant heros, Participant monstre) {
        Combat combat = new Combat(List.of(heros, monstre));
        combat.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> bonus >= 10 ? 20 : 1));
        return combat;
    }

    private static void verifier(boolean condition, String message) {
        assertTrue(condition, message);
    }

    private static class HerosInventaire implements ParticipantAvecInventaire {
        private final String id;
        private final String nom;
        private final List<ObjetInventaire> inventaire = new ArrayList<>();
        private int pv;
        private final int pvMax = 20;
        private String armeEquipeeId;
        private String armureEquipeeId;

        HerosInventaire(String id, String nom, int pvInitial, int bonusInitiative) {
            this.id = id;
            this.nom = nom;
            this.pv = pvInitial;
            this.bonusInitiative = bonusInitiative;
        }

        private final int bonusInitiative;

        public String getId() {
            return id;
        }

        public String getNom() {
            return nom;
        }

        public int getPointsDeVieActuels() {
            return pv;
        }

        public int getClasseArmure() {
            return 10;
        }

        public int getBonusInitiative() {
            return bonusInitiative;
        }

        public EquipeCombat getEquipe() {
            return EquipeCombat.HEROS;
        }

        public boolean estCapableDeCombattre() {
            return pv > 0;
        }

        public void recevoirDegats(int degats) {
            pv = Math.max(0, pv - Math.max(0, degats));
        }

        public String getClassePersonnage() {
            return "Guerrier";
        }

        public List<ObjetInventaire> getInventaire() {
            return inventaire;
        }

        public String getArmeEquipeeId() {
            return armeEquipeeId;
        }

        public void setArmeEquipeeId(String id) {
            armeEquipeeId = id;
        }

        public String getArmureEquipeeId() {
            return armureEquipeeId;
        }

        public void setArmureEquipeeId(String id) {
            armureEquipeeId = id;
        }

        public int getPointsDeVieMax() {
            return pvMax;
        }

        public void recevoirSoins(int soins) {
            pv = Math.min(pvMax, pv + Math.max(0, soins));
        }
    }
}
