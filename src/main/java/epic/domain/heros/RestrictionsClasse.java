package epic.domain.heros;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static epic.domain.heros.CategorieEquipement.ARC;
import static epic.domain.heros.CategorieEquipement.ARME_DE_MELEE;
import static epic.domain.heros.CategorieEquipement.ARMURE_LEGERE;
import static epic.domain.heros.CategorieEquipement.ARMURE_LOURDE;
import static epic.domain.heros.CategorieEquipement.BATON;
import static epic.domain.heros.CategorieEquipement.DAGUE;
import static epic.domain.heros.CategorieEquipement.EPEE;
import static epic.domain.heros.CategorieEquipement.MASSE;
import static epic.domain.heros.ClasseHeros.CLERC;
import static epic.domain.heros.ClasseHeros.GUERRIER;
import static epic.domain.heros.ClasseHeros.MAGE;
import static epic.domain.heros.ClasseHeros.RODEUR;

public class RestrictionsClasse {
    private final Map<ClasseHeros, Set<CategorieEquipement>> autorisations = new EnumMap<>(ClasseHeros.class);

    public static RestrictionsClasse parDefaut() {
        return new RestrictionsClasse()
                .autoriser(GUERRIER, ARME_DE_MELEE, ARMURE_LEGERE, ARMURE_LOURDE)
                .autoriser(RODEUR, ARC, DAGUE, EPEE, ARMURE_LEGERE)
                .autoriser(MAGE, BATON, DAGUE)
                .autoriser(CLERC, MASSE, BATON, ARMURE_LEGERE, ARMURE_LOURDE);
    }

    public RestrictionsClasse autoriser(ClasseHeros classe, CategorieEquipement... categories) {
        autorisations.computeIfAbsent(classe, c -> EnumSet.noneOf(CategorieEquipement.class))
                .addAll(Arrays.asList(categories));
        return this;
    }

    public boolean autorise(ClasseHeros classe, Equipable equipable) {
        Set<CategorieEquipement> permises = autorisations.getOrDefault(classe, Set.of());
        return !Collections.disjoint(permises, equipable.categories());
    }
}
