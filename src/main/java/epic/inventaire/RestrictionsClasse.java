package epic.inventaire;

import epic.modele.CategorieEquipement;
import epic.modele.ClasseHeros;
import epic.modele.Equipable;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static epic.modele.CategorieEquipement.ARC;
import static epic.modele.CategorieEquipement.ARME_DE_MELEE;
import static epic.modele.CategorieEquipement.ARMURE_LEGERE;
import static epic.modele.CategorieEquipement.ARMURE_LOURDE;
import static epic.modele.CategorieEquipement.BATON;
import static epic.modele.CategorieEquipement.DAGUE;
import static epic.modele.CategorieEquipement.EPEE;
import static epic.modele.CategorieEquipement.MASSE;
import static epic.modele.ClasseHeros.CLERC;
import static epic.modele.ClasseHeros.GUERRIER;
import static epic.modele.ClasseHeros.MAGE;
import static epic.modele.ClasseHeros.RODEUR;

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
