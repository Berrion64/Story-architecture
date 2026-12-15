package rpg.creature;

public class Attaque {
    private final String nom;
    private final int bonusAttaque;
    private final int nombreDes;
    private final int facesDe;
    private final int bonusDegats;

    public Attaque(String nom, int bonusAttaque,
                   int nombreDes, int facesDe,
                   int bonusDegats) {
        if (nom == null || nom.isBlank()
                || nombreDes < 1 || facesDe < 1) {
            throw new IllegalArgumentException(
                    "Attaque invalide");
        }

        this.nom = nom;
        this.bonusAttaque = bonusAttaque;
        this.nombreDes = nombreDes;
        this.facesDe = facesDe;
        this.bonusDegats = bonusDegats;
    }

    public String getNom() {
        return nom;
    }

    public int getBonusAttaque() {
        return bonusAttaque;
    }

    public int getNombreDes() {
        return nombreDes;
    }

    public int getFacesDe() {
        return facesDe;
    }

    public int getBonusDegats() {
        return bonusDegats;
    }

    public String getDescriptionDegats() {
        return nombreDes + "d" + facesDe
                + " + " + bonusDegats;
    }
}