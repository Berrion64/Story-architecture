package epic;

import epic.domain.heros.Caracteristique;
import epic.domain.heros.Caracteristiques;
import epic.domain.heros.ClasseHeros;
import epic.domain.heros.CreationHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.NomHeros;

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
        Caracteristiques valeurs = new Caracteristiques(caracteristiques);
        int pvMax = classe.getPvBase() + valeurs.modificateur(Caracteristique.CONSTITUTION);
        return new Heros(creation(classe, caracteristiques, pvMax));
    }

    private static CreationHeros creation(ClasseHeros classe, Map<Caracteristique, Integer> caracteristiques, int pvMax) {
        int numero = SEQUENCE.incrementAndGet();
        return new CreationHeros("h" + numero, nomUnique(numero), classe, new Caracteristiques(caracteristiques),
                pvMax, MAGIE_MAX.get(classe));
    }

    private static NomHeros nomUnique(int numero) {
        StringBuilder suffixe = new StringBuilder();
        for (int reste = numero; reste > 0; reste /= 26) {
            suffixe.append((char) ('a' + reste % 26));
        }
        return new NomHeros("Heros " + suffixe);
    }
}
