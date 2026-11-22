package epic.mock;

import epic.modele.Heros;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.ports.RencontresRemportees;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MOCK de l'étape 0 : remplace les dépôts de A (héros), B (parties) et D (rencontres) tant qu'ils n'existent pas.
 * À l'intégration : supprimer cette classe et {@code web.ConfigMocks}; les vrais dépôts implémentent les ports.
 */
public class DepotsMemoire implements DepotHeros, DepotParties, RencontresRemportees {
    private final Map<String, Heros> heros = new ConcurrentHashMap<>();
    private final Map<String, Partie> parties = new ConcurrentHashMap<>();
    private final Map<String, Rencontre> rencontres = new ConcurrentHashMap<>();

    public Heros sauver(Heros h) {
        heros.put(h.getId(), h);
        return h;
    }

    public Partie sauver(Partie p) {
        parties.put(p.getId(), p);
        return p;
    }

    public void enregistrerRencontreRemportee(String partieId, Rencontre rencontre) {
        rencontres.put(cle(partieId, rencontre.id()), rencontre);
    }

    @Override public Optional<Heros> trouverHeros(String herosId) {
        return Optional.ofNullable(heros.get(herosId));
    }

    @Override public Optional<Partie> trouverPartie(String partieId) {
        return Optional.ofNullable(parties.get(partieId));
    }

    @Override public Optional<Partie> trouverPartieDuHeros(String herosId) {
        return parties.values().stream().filter(p -> p.getGroupe().contains(herosId)).findFirst();
    }

    @Override public Optional<Rencontre> trouver(String partieId, String rencontreId) {
        return Optional.ofNullable(rencontres.get(cle(partieId, rencontreId)));
    }

    private static String cle(String partieId, String rencontreId) {
        return partieId + "/" + rencontreId;
    }
}
