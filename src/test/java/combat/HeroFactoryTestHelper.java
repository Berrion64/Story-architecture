package combat;

import epic.domain.hero.creation.HeroFactory;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.infrastructure.CatalogueMemoire;

final class HeroFactoryTestHelper {

    private HeroFactoryTestHelper() {}

    static HeroFactory creerFactory() {
        return new HeroFactory(
                new EquipementInitial(
                        CatalogueMemoire.parDefaut(),
                        new Equipement(
                                RestrictionsClasse.parDefaut()
                        )
                )
        );
    }
}
