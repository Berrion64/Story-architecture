package test.com.heros;

import com.rpg.domaine.exception.NomHerosInvalideException;
import com.rpg.domaine.heros.NomHeros;

public class TestNomHeros {

    public static void main(String[] args) {
        System.out.println("=== TEST : VALIDATION DU NOM DE HEROS ===");

        // Test 1 : Nom valide classique
        NomHeros nom1 = new NomHeros("Thorin");
        System.out.println("[SUCCES] Test 1 : 'Thorin' est accepte -> " + nom1.getValeur());

        // Test 2 : Nom compose avec espace
        NomHeros nom2 = new NomHeros("Jean Pierre");
        System.out.println("[SUCCES] Test 2 : 'Jean Pierre' est accepte -> " + nom2.getValeur());

        // Test 3 : Nom trop court (moins de 2 caracteres)
        try {
            new NomHeros("A");
            System.out.println("[ECHEC] : Le nom 'A' aurait du etre refuse !");
        } catch (NomHerosInvalideException e) {
            System.out.println("[SUCCES] Test 3 : Nom trop court 'A' bien bloque");
        }

        // Test 4 : Nom trop long (plus de 30 caracteres)
        try {
            new NomHeros("CeNomDePersonnageEstBeaucoupTropLongPourLeJeu");
            System.out.println("[ECHEC] : Le nom trop long aurait du etre refuse !");
        } catch (NomHerosInvalideException e) {
            System.out.println("[SUCCES] Test 4 : Nom trop long bien bloque");
        }

        // Test 5 : Nom contenant des chiffres ou symboles
        try {
            new NomHeros("Mage123");
            System.out.println("[ECHEC] : 'Mage123' aurait du etre refuse !");
        } catch (NomHerosInvalideException e) {
            System.out.println("[SUCCES] Test 5 : Chiffres interdits bien bloques");
        }

        // Test 6 : Nom avec espace au debut ou a la fin
        try {
            new NomHeros(" Thorin");
            System.out.println("[ECHEC] : L'espace au debut aurait du etre refuse !");
        } catch (NomHerosInvalideException e) {
            System.out.println("[SUCCES] Test 6 : Espace au debut bien bloque");
        }
    }
}
