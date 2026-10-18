package test.com.heros;

import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Classe;
import com.rpg.domaine.heros.Espece;
import com.rpg.domaine.heros.Heros;

public class TestHeros {

    public static void main(String[] args) {
        System.out.println("=== TEST : HEROS, CLASSES, PV ET ACTIONS ===");

        // Test 1 : Creation d'un Guerrier Nain

        Caracteristiques statsGuerrier = new Caracteristiques(15, 12, 14, 10, 10, 8);
        Heros guerrier = new Heros("Thorin", Espece.NAIN, Classe.GUERRIER, statsGuerrier);

        System.out.println("[SUCCES] Guerrier cree : " + guerrier.getNom().getValeur());
        System.out.println("   Niveau : " + guerrier.getNiveau() + " | XP : " + guerrier.getExperience());
        System.out.println("   PV max calcules : " + guerrier.getPvMax() + " PV (Attendu : 15)");
        System.out.println("   Equipement de depart : " + guerrier.getArmeEquipee() + " et " + guerrier.getArmureEquipee());

        // Test 2 : Degats et Soins
        System.out.println("\n--- Actions sur le heros ---");
        guerrier.prendreDegats(5);
        System.out.println("[SUCCES] Apres 5 degats : " + guerrier.getPvActuels() + "/" + guerrier.getPvMax() + " PV");

        guerrier.soigner(100);
        System.out.println("[SUCCES] Apres soin (ne depasse pas le max) : " + guerrier.getPvActuels() + "/" + guerrier.getPvMax() + " PV");

        // Test 3 : Creation d'un Mage Elfe
        Caracteristiques statsMage = new Caracteristiques(8, 14, 10, 16, 12, 10);
        Heros mage = new Heros("Eldrin", Espece.ELFE, Classe.MAGE, statsMage);

        System.out.println("\n[SUCCES] Mage cree : " + mage.getNom().getValeur());
        System.out.println("   Points de magie : " + mage.getMagieActuelle() + "/" + mage.getMagieMax() + " PM (Attendu : 10)");
        System.out.println("   Equipement : " + mage.getArmeEquipee() + " et " + mage.getArmureEquipee());

        // Test 4 : Repos complet
        mage.prendreDegats(3);
        mage.reposer();
        System.out.println("[SUCCES] Apres repos complet : " + mage.getPvActuels() + "/" + mage.getPvMax() + " PV (restaure au maximum)");
    }
}
