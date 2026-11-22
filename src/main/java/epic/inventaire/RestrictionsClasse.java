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

/**
 * « Restrictions d'équipement par classe » (§5 du PDF). Une classe est autorisée à utiliser certaines
 * catégories d'équipement; un équipement est utilisable s'il appartient à au moins une de ces catégories.
 * Ajouter une classe = une ligne dans {@link #parDefaut()}.
 */
public class RestrictionsClasse {
    private final Map<ClasseHeros, Set<CategorieEquipement>> autorisations = new EnumMap<>(ClasseHeros.class);

    /** Les règles de la première version. */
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

    /** Une classe sans règle déclarée n'est autorisée à rien : on refuse par prudence. */
    public boolean autorise(ClasseHeros classe, Equipable equipable) {
        Set<CategorieEquipement> permises = autorisations.getOrDefault(classe, Set.of());
        return !Collections.disjoint(permises, equipable.categories());
    }
}
