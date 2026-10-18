package test.com.joueur;

import com.rpg.domaine.exception.JoueurInvalideException;
import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Classe;
import com.rpg.domaine.heros.Espece;
import com.rpg.domaine.heros.Heros;
import com.rpg.domaine.joueur.Joueur;

public class TestJoueur {

    public static void main(String[] args) {
        System.out.println("=== TEST : JOUEUR ET SES HEROS ===");

        // Test 1 : Creation d'un joueur avec un pseudo valide
        Joueur joueur = new Joueur("Alexandre");
        System.out.println("[SUCCES] Test 1 : Joueur cree avec pseudo -> " + joueur.getPseudo());

        // Test 2 : Pseudo vide interdit
        try {
            new Joueur("");
            System.out.println("[ECHEC] : Un pseudo vide aurait du etre refuse !");
        } catch (JoueurInvalideException e) {
            System.out.println("[SUCCES] Test 2 : Pseudo vide bien bloque (" + e.getMessage() + ")");
        }

        // Test 3 : Association de heros au joueur
        Caracteristiques stats1 = new Caracteristiques(14, 12, 13, 10, 10, 10);
        Heros h1 = new Heros("Arthur", Espece.HUMAIN, Classe.GUERRIER, stats1);

        Caracteristiques stats2 = new Caracteristiques(10, 10, 10, 15, 12, 10);
        Heros h2 = new Heros("Merlin", Espece.HUMAIN, Classe.MAGE, stats2);

        joueur.ajouterHeros(h1);
        joueur.ajouterHeros(h2);

        System.out.println("[SUCCES] Test 3 : " + joueur.getNombreHeros() + " heros associes au joueur");
        System.out.println("   Heros 1 : " + joueur.getHeros().get(0).getNom());
        System.out.println("   Heros 2 : " + joueur.getHeros().get(1).getNom());
    }
}
