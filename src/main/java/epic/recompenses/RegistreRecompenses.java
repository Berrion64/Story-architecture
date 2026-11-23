package epic.recompenses;

import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Mémoire des récompenses (§17 du PDF : stockage en mémoire) : quelles rencontres ont déjà été récupérées,
 * et quel butin attend encore d'être attribué dans chaque partie.
 * <p>
 * Chaque opération « vérifier puis modifier » est faite en UN seul appel synchronisé : deux requêtes simultanées
 * ne peuvent donc ni récupérer deux fois la même rencontre (§8), ni attribuer deux fois le même objet.
 */
public class RegistreRecompenses {
    private final Set<String> rencontresRecuperees = new HashSet<>();
    private final Map<String, List<ButinEnAttente>> butinParPartie = new HashMap<>();

    public synchronized boolean estRecuperee(String partieId, String rencontreId) {
        return rencontresRecuperees.contains(cle(partieId, rencontreId));
    }

    /**
     * Marque la rencontre comme récupérée et met son butin en attente d'attribution.
     *
     * @return le butin mis en attente, ou vide si la rencontre avait déjà été récupérée (rien n'est alors modifié)
     */
    public synchronized Optional<List<ButinEnAttente>> enregistrerSiNouvelle(String partieId, String rencontreId,
                                                                             List<Objet> objets) {
        if (!rencontresRecuperees.add(cle(partieId, rencontreId))) {
            return Optional.empty();
        }
        List<ButinEnAttente> enAttente = objets.stream()
                .map(objet -> new ButinEnAttente("butin-" + UUID.randomUUID(), objet))
                .toList();
        butinParPartie.computeIfAbsent(partieId, id -> new ArrayList<>()).addAll(enAttente);
        return Optional.of(enAttente);
    }

    public synchronized List<ButinEnAttente> butinEnAttente(String partieId) {
        return List.copyOf(butinParPartie.getOrDefault(partieId, List.of()));
    }

    /**
     * Remet un butin en attente à son destinataire, puis le retire de l'attente.
     * Si le destinataire refuse l'objet (ex. inventaire plein), l'exception remonte et le butin reste en attente.
     */
    public synchronized ButinEnAttente attribuer(String partieId, String butinId, Consumer<Objet> destinataire) {
        ButinEnAttente butin = trouverButin(partieId, butinId);
        destinataire.accept(butin.objet());
        butinParPartie.get(partieId).removeIf(enAttente -> enAttente.id().equals(butinId));
        return butin;
    }

    private ButinEnAttente trouverButin(String partieId, String butinId) {
        return butinParPartie.getOrDefault(partieId, List.of()).stream()
                .filter(butin -> butin.id().equals(butinId))
                .findFirst()
                .orElseThrow(() -> new ErreurJeu(CodeErreur.BUTIN_INTROUVABLE,
                        "Butin " + butinId + " introuvable ou déjà attribué"));
    }

    private static String cle(String partieId, String rencontreId) {
        return partieId + "/" + rencontreId;
    }
}
