package epic.infrastructure;

import epic.domain.heros.Objet;
import epic.domain.recompense.ButinEnAttente;
import epic.domain.recompense.ButinIntrouvableException;
import epic.domain.recompense.RegistreRecompenses;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class RegistreRecompensesMemoire implements RegistreRecompenses {
    private final Set<String> rencontresRecuperees = new HashSet<>();
    private final Map<String, List<ButinEnAttente>> butinParPartie = new HashMap<>();

    @Override
    public synchronized boolean estRecuperee(String partieId, String rencontreId) {
        return rencontresRecuperees.contains(cle(partieId, rencontreId));
    }

    @Override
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

    @Override
    public synchronized List<ButinEnAttente> butinEnAttente(String partieId) {
        return List.copyOf(butinParPartie.getOrDefault(partieId, List.of()));
    }

    @Override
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
                .orElseThrow(() -> new ButinIntrouvableException(butinId));
    }

    private static String cle(String partieId, String rencontreId) {
        return partieId + "/" + rencontreId;
    }
}
