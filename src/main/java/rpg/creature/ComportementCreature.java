package rpg.creature;

import java.util.List;

public interface ComportementCreature {
    CibleCombat choisirCible(List<CibleCombat> cibles);
}
