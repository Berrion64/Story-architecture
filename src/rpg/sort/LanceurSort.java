package rpg.sort;

public interface LanceurSort extends CibleSort {
    int getPointsMagie();
    boolean depenserMagie(int cout);

    int getModificateurIntelligence();
    int getModificateurSagesse();
}
