package test.com.heros;

import com.rpg.domaine.exception.CaracteristiqueHorsLimitesException;
import com.rpg.domaine.heros.Caracteristiques;

public class TestCaracteristiques {

    public static void main(String[] args) {
        System.out.println("=== TEST : CARACTERISTIQUES ET MODIFICATEURS ===");

        // Test 1 : Creation valide (toutes les stats entre 3 et 18)
        Caracteristiques stats = new Caracteristiques(15, 12, 14, 10, 10, 8);
        System.out.println("[SUCCES] Test 1 : Caracteristiques valides creees (Force: " + stats.getForce() + ")");

        // Test 2 : Valeur trop basse (< 3)
        try {
            new Caracteristiques(2, 10, 10, 10, 10, 10);
            System.out.println("[ECHEC] : La valeur 2 aurait du etre refusee !");
        } catch (CaracteristiqueHorsLimitesException e) {
            System.out.println("[SUCCES] Test 2 : Valeur < 3 bien refusee (" + e.getMessage() + ")");
        }

        // Test 3 : Valeur trop haute (> 18 a la creation)
        try {
            new Caracteristiques(19, 10, 10, 10, 10, 10);
            System.out.println("[ECHEC] : La valeur 19 aurait du etre refusee !");
        } catch (CaracteristiqueHorsLimitesException e) {
            System.out.println("[SUCCES] Test 3 : Valeur > 18 bien refusee");
        }

        // Test 4 : Verification des modificateurs : (valeur - 10) / 2
        System.out.println("\n--- Verification des calculs de modificateurs ---");
        System.out.println("Score 3  -> Modificateur : " + Caracteristiques.getModificateur(3) + " (Attendu : -4)");
        System.out.println("Score 10 -> Modificateur : " + Caracteristiques.getModificateur(10) + " (Attendu : 0)");
        System.out.println("Score 14 -> Modificateur : " + Caracteristiques.getModificateur(14) + " (Attendu : +2)");
        System.out.println("Score 16 -> Modificateur : " + Caracteristiques.getModificateur(16) + " (Attendu : +3)");
        System.out.println("Score 20 -> Modificateur : " + Caracteristiques.getModificateur(20) + " (Attendu : +5)");
    }
}
