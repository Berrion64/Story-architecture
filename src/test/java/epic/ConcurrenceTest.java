package epic;

import epic.application.recompense.ButinOutput;
import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.Inventaire;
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

class ConcurrenceTest {
    private static final int REQUETES = 16;
    private final ScenarioJeu jeu = new ScenarioJeu();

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
        Hero guerrier = jeu.hero(HeroClass.WARRIOR);
        jeu.partie("p1", guerrier);
        jeu.rencontreRemportee("p1", "r1", 100, "potion_soin");

        Map<String, Integer> bilan = enParallele(i -> jeu.recuperer("p1", "r1"));

        assertEquals(1, bilan.get("OK"));
        assertEquals(REQUETES - 1, bilan.get(CodeErreur.RECOMPENSE_DEJA_RECUPEREE.name()));
        assertEquals(100, guerrier.getExperience());
        assertEquals(1, jeu.consulterButin("p1").size());
    }

    @Test void desAjoutsSimultanes_neDepassentJamaisLaCapacite() throws InterruptedException {
        Hero guerrier = jeu.hero(HeroClass.WARRIOR);

        Map<String, Integer> bilan = enParallele(i -> jeu.donner(guerrier, "dague"));

        assertEquals(Inventaire.CAPACITE_MAX, guerrier.nombreObjets());
        assertEquals(Inventaire.CAPACITE_MAX, bilan.get("OK"));
        assertEquals(REQUETES - Inventaire.CAPACITE_MAX, bilan.get(CodeErreur.INVENTAIRE_PLEIN.name()));
    }

    @Test void unMemeButinAttribueSimultanementADesHerosDifferents_nEstDonneQuUneFois() throws InterruptedException {
        List<Hero> groupe = List.of(jeu.hero(HeroClass.WARRIOR), jeu.hero(HeroClass.CLERIC));
        jeu.partie("p1", groupe.toArray(Hero[]::new));
        jeu.rencontreRemportee("p1", "r1", 0, "potion_soin");
        jeu.recuperer("p1", "r1");
        ButinOutput potion = jeu.consulterButin("p1").get(0);

        Map<String, Integer> bilan = enParallele(i ->
                jeu.attribuer("p1", potion.id(), groupe.get(i % groupe.size()).getId().toString()));

        int objetsRecus = groupe.stream().mapToInt(heros -> heros.nombreObjets()).sum();
        assertEquals(1, objetsRecus);
        assertEquals(1, bilan.get("OK"));
        assertTrue(jeu.consulterButin("p1").isEmpty());
    }
}
