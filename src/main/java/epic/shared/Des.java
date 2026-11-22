package epic.shared;

import java.util.List;

/**
 * Contrat du module de dés : {@code roll(nb, faces, bonus) -> ResultatDe}.
 * <p>
 * C'est une interface (et non une classe statique) pour respecter l'exigence du §13 du PDF :
 * les tests doivent pouvoir imposer le résultat d'un jet (soin précis, d20 à 1 ou 20, etc.).
 * En production on injecte {@link DesAleatoires}; en test, un faux module qui retourne des jets connus.
 */
public interface Des {

    /** @param total somme des jets + bonus; @param jets valeur de chaque dé; @param bonus bonus fixe ajouté. */
    record ResultatDe(int total, List<Integer> jets, int bonus) {}

    ResultatDe roll(int nb, int faces, int bonus);
}
