package epic.application.recompense;

import epic.domain.partie.DepotParties;
import epic.domain.recompense.RegistreRecompenses;

import java.util.List;

public class ConsulterButin {
    private final DepotParties parties;
    private final RegistreRecompenses registre;

    public ConsulterButin(DepotParties parties, RegistreRecompenses registre) {
        this.parties = parties;
        this.registre = registre;
    }

    public List<ButinOutput> executer(String partieId) {
        parties.obtenirPartie(partieId);
        return registre.butinEnAttente(partieId).stream().map(ButinOutput::de).toList();
    }
}
