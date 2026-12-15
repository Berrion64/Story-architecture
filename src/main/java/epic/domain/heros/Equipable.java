package epic.domain.heros;

import java.util.Set;

public interface Equipable extends Objet {
    Set<CategorieEquipement> categories();

    void equiperSur(Inventaire inventaire);
}
