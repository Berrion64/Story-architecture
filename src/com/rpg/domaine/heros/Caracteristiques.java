package com.rpg.domaine.heros;

import com.rpg.domaine.exception.CaracteristiqueHorsLimitesException;

public class Caracteristiques {

    private int force;
    private int dexterite;
    private int constitution;
    private int intelligence;
    private int sagesse;
    private int charisme;

    public Caracteristiques(int force, int dexterite, int constitution,
                            int intelligence, int sagesse, int charisme) {

        // Vérification de la règle : chaque valeur de départ doit être entre 3 et 18
        validerBorneDepart("Force", force);
        validerBorneDepart("Dextérité", dexterite);
        validerBorneDepart("Constitution", constitution);
        validerBorneDepart("Intelligence", intelligence);
        validerBorneDepart("Sagesse", sagesse);
        validerBorneDepart("Charisme", charisme);

        this.force = force;
        this.dexterite = dexterite;
        this.constitution = constitution;
        this.intelligence = intelligence;
        this.sagesse = sagesse;
        this.charisme = charisme;
    }

    private void validerBorneDepart(String nom, int valeur) {
        if (valeur < 3 || valeur > 18) {
            throw new CaracteristiqueHorsLimitesException(
                    nom + " doit être comprise entre 3 et 18 à la création (valeur reçue: " + valeur + ")"
            );
        }
    }

    // Application des bonus selon l'espèce choisie
    public void appliquerBonusEspece(Espece espece) {
        if (espece == null) return;

        switch (espece) {
            case HUMAIN -> {
                // +1 à toutes les caractéristiques
                this.force += 1;
                this.dexterite += 1;
                this.constitution += 1;
                this.intelligence += 1;
                this.sagesse += 1;
                this.charisme += 1;
            }
            case ELFE -> {
                // +2 Dextérité, +1 Intelligence
                this.dexterite += 2;
                this.intelligence += 1;
            }
            case NAIN -> {
                // +2 Constitution, +1 Force
                this.constitution += 2;
                this.force += 1;
            }
            case ORC -> {
                // +2 Force, +1 Constitution, -1 Intelligence
                this.force += 2;
                this.constitution += 1;
                this.intelligence -= 1;
            }
        }

        // Règle du jeu : une caractéristique ne peut jamais dépasser 20
        limiterAuPlafond();

        // TODO: Gérer les éventuels effets magiques temporaires dans les séances futures
    }

    private void limiterAuPlafond() {
        if (this.force > 20) this.force = 20;
        if (this.dexterite > 20) this.dexterite = 20;
        if (this.constitution > 20) this.constitution = 20;
        if (this.intelligence > 20) this.intelligence = 20;
        if (this.sagesse > 20) this.sagesse = 20;
        if (this.charisme > 20) this.charisme = 20;
    }

    // Calcul du modificateur : (valeur - 10) / 2 arrondi vers le bas
    public static int getModificateur(int valeur) {
        return Math.floorDiv(valeur - 10, 2);
    }

    // Méthodes pratiques pour obtenir les modificateurs de chaque stat
    public int getModificateurForce() {
        return getModificateur(this.force);
    }

    public int getModificateurDexterite() {
        return getModificateur(this.dexterite);
    }

    public int getModificateurConstitution() {
        return getModificateur(this.constitution);
    }

    public int getModificateurIntelligence() {
        return getModificateur(this.intelligence);
    }

    public int getModificateurSagesse() {
        return getModificateur(this.sagesse);
    }

    public int getModificateurCharisme() {
        return getModificateur(this.charisme);
    }

    // Getters simples
    public int getForce() { return force; }
    public int getDexterite() { return dexterite; }
    public int getConstitution() { return constitution; }
    public int getIntelligence() { return intelligence; }
    public int getSagesse() { return sagesse; }
    public int getCharisme() { return charisme; }
}
