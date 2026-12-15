package epic.application.inventaire;

import epic.domain.hero.repository.HeroRepository;

public class ConsulterInventaire {

    private final RechercheHero rechercheHero;

    public ConsulterInventaire(HeroRepository heroes) {
        this.rechercheHero = new RechercheHero(heroes);
    }

    public InventaireOutput executer(String herosId) {
        return InventaireOutput.de(
                rechercheHero.obtenir(herosId)
        );
    }
}
