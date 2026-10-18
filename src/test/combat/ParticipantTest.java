package test.combat;

import combat.domain.EquipeCombat;
import combat.domain.Participant;

public class ParticipantTest implements Participant {

    private final String id;
    private final String nom;
    private final int bonusInitiative;
    private final EquipeCombat equipe;
    private int pointsDeVie = 20;

    public ParticipantTest(String id, String nom, int bonusInitiative, EquipeCombat equipe) {
        this.id = id;
        this.nom = nom;
        this.bonusInitiative = bonusInitiative;
        this.equipe = equipe;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public int getPointsDeVieActuels() {
        return pointsDeVie;
    }

    @Override
    public int getClasseArmure() {
        return 10;
    }

    @Override
    public int getBonusInitiative() {
        return bonusInitiative;
    }

    @Override
    public EquipeCombat getEquipe() {
        return equipe;
    }

    @Override
    public boolean estCapableDeCombattre() {
        return pointsDeVie > 0;
    }

    @Override
    public void recevoirDegats(int degats) {
        if (degats > 0) {
            pointsDeVie = Math.max(0, pointsDeVie - degats);
        }
    }

    public void definirPointsDeVie(int pointsDeVie) {
        if (pointsDeVie < 0) {
            throw new IllegalArgumentException("Les points de vie ne peuvent pas être négatifs.");
        }

        this.pointsDeVie = pointsDeVie;
    }
}
