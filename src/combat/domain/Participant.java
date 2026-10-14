package combat.domain;

public interface Participant {

    String getId();

    String getNom();

    int getPointsDeVieActuels();

    int getClasseArmure();

    int getBonusInitiative();

    EquipeCombat getEquipe();

    boolean estCapableDeCombattre();

    void recevoirDegats(int degats);
}
