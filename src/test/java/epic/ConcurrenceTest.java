package epic;

import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Inventaire;
import epic.recompenses.ButinEnAttente;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plusieurs requêtes simultanées ne doivent jamais contourner une règle du jeu (§1 : « le serveur constitue la
 * source de vérité »; §7 : 10 objets max; §8 : une rencontre remportée ne se récupère qu'une fois).
 */
class ConcurrenceTest {
    private static final int REQUETES = 16;
    private final ScenarioJeu jeu = new ScenarioJeu();

    /** Lance {@code REQUETES} actions en même temps; retourne le nombre de succès et d'échecs par code. */
    private static Map<String, Integer> enParallele(IntConsumer action) throws InterruptedException {
        Map<String, Integer> bilan = new ConcurrentHashMap<>();
        CountDownLatch depart = new CountDownLatch(1);
        ExecutorService executeur = Executors.newFixedThreadPool(REQUETES);
        for (int i = 0; i < REQUETES; i++) {
            int numero = i;
            executeur.submit(() -> bilan.merge(executer(depart, () -> action.accept(numero)), 1, Integer::sum));
        }
        depart.countDown();
        executeur.shutdown();
        assertTrue(executeur.awaitTermination(10, TimeUnit.SECONDS));
        return bilan;
    }

    private static String executer(CountDownLatch depart, Runnable action) {
        try {
            depart.await();
            action.run();
            return "OK";
        } catch (ErreurJeu erreur) {
            return erreur.getCode().name();
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            return "INTERROMPU";
        }
    }

    @Test void desRecuperationsSimultanees_neDistribuentLXpQuUneFois() throws InterruptedException {
        Heros guerrier = jeu.heros(ClasseHeros.GUERRIER);
        jeu.partie("p1", guerrier);
        jeu.rencontreRemportee("p1", "r1", 100, "potion_soin");

        Map<String, Integer> bilan = enParallele(i -> jeu.recompenses.recuperer("p1", "r1"));

        assertEquals(1, bilan.get("OK"));
        assertEquals(REQUETES - 1, bilan.get(CodeErreur.RECOMPENSE_DEJA_RECUPEREE.name()));
        assertEquals(100, guerrier.getXp());
        assertEquals(1, jeu.butin.consulter("p1").size());
    }

    @Test void desAjoutsSimultanes_neDepassentJamaisLaCapacite() throws InterruptedException {
        Heros guerrier = jeu.heros(ClasseHeros.GUERRIER);

        Map<String, Integer> bilan = enParallele(i -> jeu.donner(guerrier, "dague"));

        assertEquals(Inventaire.CAPACITE_MAX, guerrier.getInventaire().taille());
        assertEquals(Inventaire.CAPACITE_MAX, bilan.get("OK"));
        assertEquals(REQUETES - Inventaire.CAPACITE_MAX, bilan.get(CodeErreur.INVENTAIRE_PLEIN.name()));
    }

    @Test void unMemeButinAttribueSimultanementADesHerosDifferents_nEstDonneQuUneFois() throws InterruptedException {
        List<Heros> groupe = List.of(jeu.heros(ClasseHeros.GUERRIER), jeu.heros(ClasseHeros.CLERC));
        jeu.partie("p1", groupe.toArray(Heros[]::new));
        jeu.rencontreRemportee("p1", "r1", 0, "potion_soin");
        jeu.recompenses.recuperer("p1", "r1");
        ButinEnAttente potion = jeu.butin.consulter("p1").get(0);

        Map<String, Integer> bilan = enParallele(i ->
                jeu.butin.attribuer("p1", potion.id(), groupe.get(i % groupe.size()).getId()));

        int objetsRecus = groupe.stream().mapToInt(heros -> heros.getInventaire().taille()).sum();
        assertEquals(1, objetsRecus);
        assertEquals(1, bilan.get("OK"));
        assertTrue(jeu.butin.consulter("p1").isEmpty());
    }
}
