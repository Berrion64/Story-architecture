package epic;

import epic.modele.Caracteristique;
import epic.modele.ClasseHeros;
import epic.modele.Heros;

import java.util.concurrent.atomic.AtomicInteger;

/** Fabrique de héros fictifs pour les tests (remplacée par le vrai code de A à l'intégration). */
final class HerosMock {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private HerosMock() {}

    /**
     * Héros de niveau 1 : Force 14 (+2), Dextérité 12 (+1), Constitution 14 (+2), le reste à 10.
     * PV max = PV de base de la classe + modificateur de Constitution (§6 du PDF).
     */
    static Heros creer(ClasseHeros classe) {
        int numero = SEQUENCE.incrementAndGet();
        Heros heros = new Heros();
        heros.setId("h" + numero);
        heros.setNom("Heros" + numero);
        heros.setEspece("Humain");
        heros.setClasse(classe);
        heros.getCaracteristiques().put(Caracteristique.FORCE, 14);
        heros.getCaracteristiques().put(Caracteristique.DEXTERITE, 12);
        heros.getCaracteristiques().put(Caracteristique.CONSTITUTION, 14);
        heros.getCaracteristiques().put(Caracteristique.INTELLIGENCE, 10);
        heros.getCaracteristiques().put(Caracteristique.SAGESSE, 10);
        heros.getCaracteristiques().put(Caracteristique.CHARISME, 10);
        int pvMax = Math.max(1, classe.getPvBase() + heros.getModificateur(Caracteristique.CONSTITUTION));
        heros.setPvMax(pvMax);
        heros.setPvActuels(pvMax);
        return heros;
    }

    static Heros guerrier() {
        return creer(ClasseHeros.GUERRIER);
    }
}
