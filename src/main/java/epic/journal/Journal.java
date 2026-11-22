package epic.journal;

import java.util.List;

/**
 * Journal des événements d'une partie (§16 du PDF) : historique lisible, dans l'ordre chronologique.
 * <p>
 * <b>Contrat de l'étape 0, à livrer EN PREMIER :</b> B, C et D reçoivent un {@code Journal} (injection par le
 * constructeur) et appellent {@link #logEvenement(String, String)}. Dans leurs tests, ils utilisent
 * {@link JournalMemoire} (c'est la vraie implémentation) ou un faux journal de leur cru.
 */
public interface Journal {

    /** Ajoute un message à la fin du journal de la partie. */
    void logEvenement(String partieId, String message);

    /** Événements de la partie, du plus ancien au plus récent (liste vide si la partie n'a rien journalisé). */
    List<Evenement> consulter(String partieId);
}
