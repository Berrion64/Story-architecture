package epic;

import epic.modele.Caracteristique;
import epic.modele.ClasseHeros;
import epic.modele.Heros;

import java.util.concurrent.atomic.AtomicInteger;

/** Fabrique de héros fictif pour les tests. Remplacée par le vrai code de A à l'intégration. */
public final class HerosMock {
    private static final AtomicInteger N = new AtomicInteger();
    private HerosMock() {}

    public static Heros creer() { return creer(ClasseHeros.GUERRIER); }

    public static Heros creer(ClasseHeros classe) {
        int n = N.incrementAndGet();
        Heros h = new Heros();
        h.setId("h" + n);
        h.setNom("Heros" + n);
        h.setEspece("Humain");
        h.setClasse(classe);
        h.getCaracteristiques().put(Caracteristique.FORCE, 14);
        h.getCaracteristiques().put(Caracteristique.DEXTERITE, 12);
        h.getCaracteristiques().put(Caracteristique.CONSTITUTION, 14);
        h.getCaracteristiques().put(Caracteristique.INTELLIGENCE, 10);
        h.getCaracteristiques().put(Caracteristique.SAGESSE, 10);
        h.getCaracteristiques().put(Caracteristique.CHARISME, 10);
        h.setPvActuels(12);
        h.setPvMax(12);
        return h;
    }
}
