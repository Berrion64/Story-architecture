package epic.H8;
import epic.domain.heros.*; import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class RetirerEquipementTest {
 private static final String WEAPON_ID="weapon-fixture"; private static final String ARMOR_ID="armor-fixture";
 private static final Arme A_DAGGER=new Arme(WEAPON_ID,"dagger","Dague",new De(1,4,0),Caracteristique.DEXTERITE,java.util.Set.of(CategorieEquipement.DAGUE));
 private static final Armure LEATHER_ARMOR=new Armure(ARMOR_ID,"leather-armor","Cuir",11,true,java.util.Set.of(CategorieEquipement.ARMURE_LEGERE));
 @Test void retirerArmeConserveObjetEtLaisseEmplacementVide(){
  // Given : l'arme appartient à l'inventaire et est équipée.
  Inventaire inventaire=new Inventaire(); inventaire.ajouter(A_DAGGER); inventaire.equiperArme(A_DAGGER);
  // When : on retire l'arme de l'emplacement équipé.
  inventaire.retirerArmeEquipee();
  // Then : l'emplacement est vide, mais l'objet demeure dans l'inventaire.
  assertTrue(inventaire.armeEquipee().isEmpty()); assertEquals(1,inventaire.taille()); assertSame(A_DAGGER,inventaire.trouver(WEAPON_ID));
 }
 @Test void retirerArmureConserveObjetEtEmplacementVide(){
  // Given : une armure possédée et équipée.
  Inventaire inventaire=new Inventaire(); inventaire.ajouter(LEATHER_ARMOR); inventaire.equiperArmure(LEATHER_ARMOR);
  // When : on retire l'armure.
  inventaire.retirerArmureEquipee();
  // Then : elle n'est plus portée, mais reste dans le sac.
  assertTrue(inventaire.armureEquipee().isEmpty()); assertEquals(1,inventaire.taille()); assertSame(LEATHER_ARMOR,inventaire.trouver(ARMOR_ID));
 }
}
