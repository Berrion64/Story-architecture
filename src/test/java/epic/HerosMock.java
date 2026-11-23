package epic;

import epic.modele.Caracteristique;
import epic.modele.ClasseHeros;
import epic.modele.CreationHeros;
import epic.modele.Heros;
import epic.shared.Contrats;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

final class HerosMock {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private static final Map<Caracteristique, Integer> CARACTERISTIQUES = Map.of(
            Caracteristique.FORCE, 14,
            Caracteristique.DEXTERITE, 12,
            Caracteristique.CONSTITUTION, 14,
            Caracteristique.INTELLIGENCE, 10,
            Caracteristique.SAGESSE, 10,
            Caracteristique.CHARISME, 10);

    private static final Map<ClasseHeros, Integer> MAGIE_MAX = Map.of(
            ClasseHeros.GUERRIER, 0,
            ClasseHeros.RODEUR, 0,
            ClasseHeros.MAGE, 10,
            ClasseHeros.CLERC, 8);

    private HerosMock() {}

    static Heros creer(ClasseHeros classe) {
        return creer(classe, CARACTERISTIQUES);
    }

    static Heros guerrier() {
        return creer(ClasseHeros.GUERRIER);
    }

    static Heros avecCaracteristique(ClasseHeros classe, Caracteristique caracteristique, int valeur) {
        Map<Caracteristique, Integer> caracteristiques = new EnumMap<>(CARACTERISTIQUES);
        caracteristiques.put(caracteristique, valeur);
        return creer(classe, caracteristiques);
    }

    static Heros guerrierAvecPv(int pvActuels, int pvMax) {
        return blesser(new Heros(creation(ClasseHeros.GUERRIER, CARACTERISTIQUES, pvMax)), pvActuels);
    }

    static Heros blesser(Heros heros, int pvRestants) {
        heros.subirDegats(heros.getPvMax() - pvRestants);
        return heros;
    }

    private static Heros creer(ClasseHeros classe, Map<Caracteristique, Integer> caracteristiques) {
        int pvMax = classe.getPvBase() + Contrats.getModificateur(caracteristiques.get(Caracteristique.CONSTITUTION));
        return new Heros(creation(classe, caracteristiques, pvMax));
    }

    private static CreationHeros creation(ClasseHeros classe, Map<Caracteristique, Integer> caracteristiques, int pvMax) {
        int numero = SEQUENCE.incrementAndGet();
        return new CreationHeros("h" + numero, "Heros" + numero, "Humain", classe, caracteristiques,
                pvMax, MAGIE_MAX.get(classe));
    }
}
