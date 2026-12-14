package epic.H7;
import epic.domain.heros.*; import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class EquipementH7Test {
 private static final String WEAPON_ID = "weapon-fixture";
 private static final Arme A_DAGGER = new Arme(WEAPON_ID,"dagger","Dague",new De(1,4,0),Caracteristique.DEXTERITE,java.util.Set.of(CategorieEquipement.DAGUE));
 @Test void equiperArmeDejaEquipeeNeChangePasLEtat(){
  // Given : une arme valide possédée et déjà équipée.
  Inventaire inventaire=new Inventaire(); inventaire.ajouter(A_DAGGER); inventaire.equiperArme(A_DAGGER);
  // When : le même objet est équipé une deuxième fois.
  inventaire.equiperArme(A_DAGGER);
  // Then : l'arme reste équipée et n'est pas dupliquée dans l'inventaire.
  assertEquals(WEAPON_ID,inventaire.armeEquipee().orElseThrow().id()); assertEquals(1,inventaire.taille());
 }
}
