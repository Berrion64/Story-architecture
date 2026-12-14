package epic.application.inventaire;

import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.DepotHeros;

public class ConsulterInventaire {

    private final DepotHeros herosDepot;
    private final RechercheHero rechercheHero;

    public ConsulterInventaire(DepotHeros herosDepot) {
        this.herosDepot = herosDepot;
        this.rechercheHero = null;
    }

    public ConsulterInventaire(HeroRepository heroes) {
        this.herosDepot = null;
        this.rechercheHero = new RechercheHero(heroes);
    }

    public InventaireOutput executer(String herosId) {
        if (rechercheHero != null) {
            return InventaireOutput.de(
                    rechercheHero.obtenir(herosId)
            );
        }

        return InventaireOutput.de(
                herosDepot.obtenirHeros(herosId)
        );
    }
}