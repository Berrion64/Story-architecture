package epic.infrastructure;

import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.partie.RencontresRemportees;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DepotsMemoire implements DepotHeros, DepotParties, RencontresRemportees {
    private final Map<String, Heros> heros = new ConcurrentHashMap<>();
    private final Map<String, Partie> parties = new ConcurrentHashMap<>();
    private final Map<String, Rencontre> rencontres = new ConcurrentHashMap<>();

    public Heros sauver(Heros h) {
        heros.put(h.getId(), h);
        return h;
    }

    @Override
    public Partie sauver(Partie p) {
        parties.put(p.getId(), p);
        return p;
    }

    @Override
    public void enregistrerRencontreRemportee(String partieId, Rencontre rencontre) {
        rencontres.put(cle(partieId, rencontre.id()), rencontre);
    }

    @Override public Optional<Heros> trouverHeros(String herosId) {
        return Optional.ofNullable(heros.get(herosId));
    }

    @Override public Optional<Partie> trouverPartie(String partieId) {
        return Optional.ofNullable(parties.get(partieId));
    }

    @Override
    public Optional<Partie> trouverPartieDuHeros(String herosId) {
        return parties.values().stream()
                .filter(partie -> partie.contientHeros(herosId))
                .filter(partie -> !partie.estTerminee())
                .findFirst();
    }

    @Override public Optional<Rencontre> trouver(String partieId, String rencontreId) {
        return Optional.ofNullable(rencontres.get(cle(partieId, rencontreId)));
    }

    private static String cle(String partieId, String rencontreId) {
        return partieId + "/" + rencontreId;
    }
}
