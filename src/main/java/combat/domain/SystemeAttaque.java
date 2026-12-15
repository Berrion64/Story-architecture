package combat.domain;

public class SystemeAttaque {

    private final combat.domain.des.LanceurDeDes lanceurDeDes;

    public combat.domain.des.LanceurDeDes getLanceurDeDes() {
        return lanceurDeDes;
    }

    public SystemeAttaque(combat.domain.des.LanceurDeDes lanceurDeDes) {
        if (lanceurDeDes == null) {
            throw new IllegalArgumentException("Le lanceur de dés est obligatoire.");
        }

        this.lanceurDeDes = lanceurDeDes;
    }


    public ResultatAttaque attaquer(Participant attaquant, Participant cible, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats) {

        return attaquer(attaquant, cible, bonusAttaque, nbDesDegats, facesDegats, bonusDegats, 0);
    }

    public ResultatAttaque attaquer(Participant attaquant, Participant cible, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats, int bonusClasseArmureCible) {
        return attaquer(attaquant, cible, bonusAttaque, nbDesDegats, facesDegats, bonusDegats, bonusClasseArmureCible, false);
    }

    /** Attaque dédiée à H9 : autorise explicitement une cible héroïne alliée. */
    public ResultatAttaque attaquer(Participant attaquant, Participant cible, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats, int bonusClasseArmureCible, boolean autoriserAllie) {

        if (attaquant == null || cible == null) {
            throw new IllegalArgumentException("L'attaquant et la cible sont obligatoires.");
        }

        if (attaquant.getId().equals(cible.getId())) {
            throw new IllegalArgumentException("Un participant ne peut pas s'attaquer lui-même.");
        }

        if (!autoriserAllie && attaquant.getEquipe() == cible.getEquipe()) {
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

        if (bonusClasseArmureCible < 0) {
            throw new IllegalArgumentException("Le bonus de classe d'armure ne peut pas être négatif.");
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

        int classeArmureEffective = cible.getClasseArmure() + bonusClasseArmureCible;

        boolean reussie = critique || totalAttaque >= classeArmureEffective;

        if (!reussie) {
            return new ResultatAttaque(false, false, resultatDe, totalAttaque, 0, "L'attaque a raté sa cible.");
        }

        int nombreDes = critique ? nbDesDegats * 2 : nbDesDegats;

        int degats = lanceurDeDes.roll(nombreDes, facesDegats, bonusDegats);

        degats = Math.max(0, degats);

        cible.recevoirDegats(degats);

        return new ResultatAttaque(true, critique, resultatDe, totalAttaque, degats, critique ? "Coup critique !" : "Attaque réussie.");
    }


    public ResultatAttaque attaquerDegatsFixes(Participant attaquant, Participant cible, int bonusAttaque, int degatsFixes, int bonusClasseArmureCible) {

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

        if (degatsFixes < 0 || bonusClasseArmureCible < 0) {
            throw new IllegalArgumentException("Les dégâts et le bonus de CA ne peuvent pas être négatifs.");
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

        int caEffective = cible.getClasseArmure() + bonusClasseArmureCible;

        if (!critique && totalAttaque < caEffective) {
            return new ResultatAttaque(false, false, resultatDe, totalAttaque, 0, "L'attaque a raté sa cible.");
        }

        cible.recevoirDegats(degatsFixes);

        return new ResultatAttaque(true, critique, resultatDe, totalAttaque, degatsFixes, critique ? "Coup critique !" : "Attaque réussie.");
    }


}