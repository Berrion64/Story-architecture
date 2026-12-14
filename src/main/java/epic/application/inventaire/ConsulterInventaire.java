package epic.application.inventaire;

import epic.domain.heros.DepotHeros;

public class ConsulterInventaire {
    private final DepotHeros herosDepot;

    public ConsulterInventaire(DepotHeros herosDepot) {
        this.herosDepot = herosDepot;
    }

    public InventaireOutput executer(String herosId) {
        return InventaireOutput.de(herosDepot.obtenirHeros(herosId));
    }
}
