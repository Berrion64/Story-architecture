package epic.infrastructure;

import epic.domain.heros.Caracteristique;
import epic.domain.heros.Caracteristiques;
import epic.domain.heros.ClasseHeros;
import epic.domain.heros.CreationHeros;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.Heros;
import epic.domain.heros.NomHeros;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;

import java.util.List;
import java.util.Map;

public final class DonneesDemo {
    private static final Map<Caracteristique, Integer> CARACTERISTIQUES = Map.of(
            Caracteristique.FORCE, 16, Caracteristique.DEXTERITE, 12, Caracteristique.CONSTITUTION, 14,
            Caracteristique.INTELLIGENCE, 10, Caracteristique.SAGESSE, 12, Caracteristique.CHARISME, 10);
    private static final Map<ClasseHeros, Integer> MAGIE_MAX = Map.of(
            ClasseHeros.GUERRIER, 0, ClasseHeros.RODEUR, 0, ClasseHeros.MAGE, 10, ClasseHeros.CLERC, 8);

    private DonneesDemo() {}

    public static Stockage peupler(Stockage stockage) {
        EquipementInitial equipementInitial =
                new EquipementInitial(stockage.catalogue(), new Equipement(RestrictionsClasse.parDefaut()));
        Heros thorin = creer(stockage, equipementInitial, "h-1", "Thorin", ClasseHeros.GUERRIER);
        creer(stockage, equipementInitial, "h-2", "Eldrin", ClasseHeros.MAGE);
        creer(stockage, equipementInitial, "h-3", "Mira", ClasseHeros.CLERC);
        thorin.ajouterObjet(stockage.catalogue().creer("potion_soin"));
        thorin.subirDegats(9);
        Partie partieDemo = new Partie("p-1", List.of("h-1", "h-2"));
        partieDemo.demarrerCombat("combat-demo");
        stockage.depots().sauver(partieDemo);
        stockage.depots().enregistrerRencontreRemportee("p-1",
                new Rencontre("r-1", "Patrouille gobeline", 150, List.of("potion_soin", "dague")));
        stockage.depots().enregistrerRencontreRemportee("p-1",
                new Rencontre("r-2", "Antre du Troll", 300, List.of("armure_cuir")));
        return stockage;
    }

    private static Heros creer(Stockage stockage, EquipementInitial equipementInitial, String id, String nom,
                               ClasseHeros classe) {
        Caracteristiques caracteristiques = new Caracteristiques(CARACTERISTIQUES);
        int pvMax = classe.getPvBase() + caracteristiques.modificateur(Caracteristique.CONSTITUTION);
        Heros heros = new Heros(new CreationHeros(id, new NomHeros(nom), classe, caracteristiques, pvMax,
                MAGIE_MAX.get(classe)));
        equipementInitial.attribuer(heros);
        return stockage.depots().sauver(heros);
    }
}
