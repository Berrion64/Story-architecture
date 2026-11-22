package epic.recompenses;

import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

/**
 * Mémoire des récompenses (§17 du PDF : stockage en mémoire) : quelles rencontres ont déjà été récupérées,
 * et quel butin attend encore d'être attribué dans chaque partie.
 */
public class RegistreRecompenses {
    private final Set<String> rencontresRecuperees = new HashSet<>();
    private final Map<String, List<ButinEnAttente>> butinParPartie = new HashMap<>();

    public synchronized boolean estRecuperee(String partieId, String rencontreId) {
        return rencontresRecuperees.contains(cle(partieId, rencontreId));
    }

    /** Marque la rencontre comme récupérée et met son butin en attente d'attribution. */
    public synchronized List<ButinEnAttente> enregistrer(String partieId, String rencontreId, List<Objet> objets) {
        rencontresRecuperees.add(cle(partieId, rencontreId));
        List<ButinEnAttente> enAttente = objets.stream()
                .map(objet -> new ButinEnAttente("butin-" + UUID.randomUUID(), objet))
                .toList();
        butinParPartie.computeIfAbsent(partieId, id -> new ArrayList<>()).addAll(enAttente);
        return enAttente;
    }

    public synchronized List<ButinEnAttente> butinEnAttente(String partieId) {
        return List.copyOf(butinParPartie.getOrDefault(partieId, List.of()));
    }

    public synchronized ButinEnAttente trouverButin(String partieId, String butinId) {
        return butinEnAttente(partieId).stream()
                .filter(butin -> butin.id().equals(butinId))
                .findFirst()
                .orElseThrow(() -> new ErreurJeu(CodeErreur.BUTIN_INTROUVABLE,
                        "Butin " + butinId + " introuvable ou déjà attribué"));
    }

    public synchronized void retirerButin(String partieId, String butinId) {
        butinParPartie.getOrDefault(partieId, new ArrayList<>()).removeIf(butin -> butin.id().equals(butinId));
    }

    private static String cle(String partieId, String rencontreId) {
        return partieId + "/" + rencontreId;
    }
}
