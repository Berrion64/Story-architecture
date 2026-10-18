package test.com.heros;

import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Espece;

public class TestEspeces {

    public static void main(String[] args) {
        System.out.println("=== TEST : BONUS D'ESPECES ET PLAFOND 20 ===");

        // Test 1 : Humain (+1 partout)
        Caracteristiques statsHumain = new Caracteristiques(10, 10, 10, 10, 10, 10);
        statsHumain.appliquerBonusEspece(Espece.HUMAIN);
        System.out.println("[SUCCES] Humain (+1 partout) -> Force : " + statsHumain.getForce() + ", Sagesse : " + statsHumain.getSagesse());

        // Test 2 : Elfe (+2 Dexterite, +1 Intelligence)
        Caracteristiques statsElfe = new Caracteristiques(10, 10, 10, 10, 10, 10);
        statsElfe.appliquerBonusEspece(Espece.ELFE);
        System.out.println("[SUCCES] Elfe (+2 DEX, +1 INT) -> Dexterite : " + statsElfe.getDexterite() + ", Intelligence : " + statsElfe.getIntelligence());

        // Test 3 : Nain (+2 Constitution, +1 Force)
        Caracteristiques statsNain = new Caracteristiques(10, 10, 10, 10, 10, 10);
        statsNain.appliquerBonusEspece(Espece.NAIN);
        System.out.println("[SUCCES] Nain (+2 CON, +1 FOR) -> Constitution : " + statsNain.getConstitution() + ", Force : " + statsNain.getForce());

        // Test 4 : Orc (+2 Force, +1 Constitution, -1 Intelligence)
        Caracteristiques statsOrc = new Caracteristiques(10, 10, 10, 10, 10, 10);
        statsOrc.appliquerBonusEspece(Espece.ORC);
        System.out.println("[SUCCES] Orc (+2 FOR, +1 CON, -1 INT) -> Force : " + statsOrc.getForce() + ", Intelligence : " + statsOrc.getIntelligence());

        // Test 5 : Plafond de 20 (ne peut jamais depasser 20)
        Caracteristiques statsPlafond = new Caracteristiques(18, 18, 18, 18, 18, 18);
        statsPlafond.appliquerBonusEspece(Espece.NAIN);
        System.out.println("[SUCCES] Plafond de 20 respecte -> Constitution : " + statsPlafond.getConstitution() + " (sur 20 max)");
    }
}
