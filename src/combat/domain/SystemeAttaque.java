package combat.domain;

public class SystemeAttaque {

    private final LanceurDeDes lanceurDeDes;

    public SystemeAttaque(LanceurDeDes lanceurDeDes) {
        if (lanceurDeDes == null) {
            throw new IllegalArgumentException("Le lanceur de dés est obligatoire.");
        }

        this.lanceurDeDes = lanceurDeDes;
    }

    public ResultatAttaque attaquer(Participant attaquant, Participant cible, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats) {

        if (attaquant == null || cible == null) {
            throw new IllegalArgumentException("L'attaquant et la cible sont obligatoires.");
        }

        if (attaquant.getId().equals(cible.getId())) {
            throw new IllegalArgumentException("Un participant ne peut pas s'attaquer lui-même.");
        }

        if (attaquant.getEquipe() == cible.getEquipe()) {
            throw new IllegalArgumentException("La cible doit appartenir à l'équipe adverse.");
        }

        if (!attaquant.estCapableDeCombattre()) {
            throw new IllegalStateException("L'attaquant ne peut plus combattre.");
        }

        if (!cible.estCapableDeCombattre()) {
            throw new IllegalStateException("La cible ne peut plus combattre.");
        }

        if (nbDesDegats < 1 || facesDegats < 1) {
            throw new IllegalArgumentException("Les dés de dégâts doivent être valides.");
        }


        int resultatDe = lanceurDeDes.roll(1, 20, 0);

        if (resultatDe < 1 || resultatDe > 20) {
            throw new IllegalStateException("Le lancer du d20 doit être compris entre 1 et 20.");
        }

        int totalAttaque = resultatDe + bonusAttaque;


        if (resultatDe == 1) {
            return new ResultatAttaque(false, false, resultatDe, totalAttaque, 0, "Échec automatique.");
        }


        boolean critique = resultatDe == 20;

        boolean reussie = critique || totalAttaque >= cible.getClasseArmure();

        if (!reussie) {
            return new ResultatAttaque(false, false, resultatDe, totalAttaque, 0, "L'attaque a raté sa cible.");
        }


        int nombreDes = critique ? nbDesDegats * 2 : nbDesDegats;

        int degats = lanceurDeDes.roll(nombreDes, facesDegats, bonusDegats);


        degats = Math.max(0, degats);


        cible.recevoirDegats(degats);

        return new ResultatAttaque(true, critique, resultatDe, totalAttaque, degats, critique ? "Coup critique !" : "Attaque réussie.");
    }
}