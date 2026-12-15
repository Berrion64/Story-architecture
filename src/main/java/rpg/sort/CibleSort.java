package rpg.sort;

import rpg.effet.EffetTemporaire;

public interface CibleSort {
    String getNom();

    int getPointsDeVie();
    int getPointsDeVieMax();

    boolean estActive();

    void recevoirDegats(int degats);
    void recevoirSoins(int soins);

    int getBonusCAMagique();

    void ajouterEffet(EffetTemporaire effet);
}
