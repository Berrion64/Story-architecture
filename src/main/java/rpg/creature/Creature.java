package rpg.creature;

public abstract class Creature {
    private final String nom;
    private final int pointsDeVieMax;
    private final int classeArmure;
    private final int bonusInitiative;
    private final int experience;
    private final Attaque attaque;
    private final ComportementCreature comportement;

    private int pointsDeVie;

    protected Creature(
            String nom,
            int pv,
            int ca,
            int initiative,
            int experience,
            Attaque attaque,
            ComportementCreature comportement) {

        if (nom == null || nom.isBlank()
                || pv <= 0 || ca < 0
                || experience < 0
                || attaque == null
                || comportement == null) {
            throw new IllegalArgumentException(
                    "Statistiques de créature invalides");
        }

        this.nom = nom;
        this.pointsDeVieMax = pv;
        this.pointsDeVie = pv;
        this.classeArmure = ca;
        this.bonusInitiative = initiative;
        this.experience = experience;
        this.attaque = attaque;
        this.comportement = comportement;
    }

    public String getNom() {
        return nom;
    }

    public int getPointsDeVie() {
        return pointsDeVie;
    }

    public int getPointsDeVieMax() {
        return pointsDeVieMax;
    }

    public int getClasseArmure() {
        return classeArmure;
    }

    public int getBonusInitiative() {
        return bonusInitiative;
    }

    public int getExperience() {
        return experience;
    }

    public Attaque getAttaque() {
        return attaque;
    }

    public boolean estVivante() {
        return pointsDeVie > 0;
    }

    public void recevoirSoins(int soins) {
        if (soins < 0) throw new IllegalArgumentException("Les soins ne peuvent pas être négatifs");
        pointsDeVie = Math.min(pointsDeVieMax, pointsDeVie + soins);
    }

    public void recevoirDegats(int degats) {
        if (degats < 0) {
            throw new IllegalArgumentException(
                    "Les dégâts ne peuvent pas être négatifs");
        }

        pointsDeVie = Math.max(0, pointsDeVie - degats);
    }

    public CibleCombat choisirCible(
            java.util.List<CibleCombat> cibles) {
        return comportement.choisirCible(cibles);
    }
}
