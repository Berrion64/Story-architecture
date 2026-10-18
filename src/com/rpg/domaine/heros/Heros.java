package com.rpg.domaine.heros;

import java.util.UUID;

public class Heros {

    private UUID id;
    private NomHeros nom;
    private Espece espece;
    private Classe classe;
    private Caracteristiques caracteristiques;

    private int niveau;
    private int experience;

    private int pvMax;
    private int pvActuels;

    private int magieMax;
    private int magieActuelle;

    private String armeEquipee;
    private String armureEquipee;

    public Heros(String nomTexte, Espece espece, Classe classe, Caracteristiques caracteristiques) {
        this.id = UUID.randomUUID();
        this.nom = new NomHeros(nomTexte);
        this.espece = espece;
        this.classe = classe;
        this.caracteristiques = caracteristiques;

        this.caracteristiques.appliquerBonusEspece(espece);

        // Étape 2 : Initialisation au niveau 1 avec 0 XP
        this.niveau = 1;
        this.experience = 0;

        // Étape 3 : Calcul des PV initiaux (PV base + modificateur de Constitution)
        int modConstitution = this.caracteristiques.getModificateurConstitution();
        this.pvMax = classe.calculerPvMaxInitial(modConstitution);
        this.pvActuels = this.pvMax;

        // Étape 4 : Magie de base selon la classe (pleine à la création)
        this.magieMax = classe.getMagieBase();
        this.magieActuelle = this.magieMax;

        // Étape 5 : Équipement de départ selon la classe
        this.armeEquipee = classe.getArmeInitiale();
        this.armureEquipee = classe.getArmureInitiale();

        // TODO: Ajouter l'inventaire complet (limite de 10 objets) avec le coéquipier responsable
        // TODO: Ajouter la vérification d'unicité globale du nom avant création
    }

    // Le modificateur réel réutilisé par les autres membres de l'équipe
    public int getModificateurConstitution() {
        return this.caracteristiques.getModificateurConstitution();
    }

    public int getModificateurForce() {
        return this.caracteristiques.getModificateurForce();
    }

    public int getModificateurDexterite() {
        return this.caracteristiques.getModificateurDexterite();
    }

    // Actions simples du héros (Tell, Don't Ask)
    public void prendreDegats(int montant) {
        if (montant <= 0) return;
        this.pvActuels = Math.max(0, this.pvActuels - montant);
    }

    public void soigner(int montant) {
        if (montant <= 0) return;
        this.pvActuels = Math.min(this.pvMax, this.pvActuels + montant);
    }

    public boolean depenserMagie(int cout) {
        if (cout < 0 || this.magieActuelle < cout) return false;
        this.magieActuelle -= cout;
        return true;
    }

    public void reposer() {
        // Le repos restaure tous les PV et toute la magie.
        this.pvActuels = this.pvMax;
        this.magieActuelle = this.magieMax;
    }

    /** Ajoute de l'expérience et applique automatiquement les niveaux gagnés. */
    public int gagnerExperience(int montant) {
        if (montant < 0) throw new IllegalArgumentException("L'XP ne peut pas être négative.");
        if (montant == 0 || niveau >= 5) return 0;
        experience += montant;
        int niveauxGagnes = 0;
        while (niveau < 5 && experience >= seuilExperiencePourNiveau(niveau + 1)) {
            monterNiveau();
            niveauxGagnes++;
        }
        return niveauxGagnes;
    }

    /** Seuil total d'XP nécessaire pour atteindre le niveau demandé. */
    public static int seuilExperiencePourNiveau(int niveauCible) {
        return switch (niveauCible) {
            case 1 -> 0;
            case 2 -> 300;
            case 3 -> 900;
            case 4 -> 2700;
            case 5 -> 6500;
            default -> throw new IllegalArgumentException("Le niveau doit être entre 1 et 5.");
        };
    }

    private void monterNiveau() {
        niveau++;
        // Progression inspirée des dés de vie associés aux classes : gain moyen arrondi vers le haut.
        int gainPv = Math.max(1, (classe.getPvBase() / 2) + 1 + getModificateurConstitution());
        pvMax += gainPv;
        pvActuels = Math.min(pvMax, pvActuels + gainPv);
        // La magie maximale n'augmente pas automatiquement : aucune règle chiffrée n'est fournie.
    }

    public boolean estHorsCombat() {
        return this.pvActuels == 0;
    }

    // Getters
    public UUID getId() { return id; }
    public NomHeros getNom() { return nom; }
    public Espece getEspece() { return espece; }
    public Classe getClasse() { return classe; }
    public Caracteristiques getCaracteristiques() { return caracteristiques; }
    public int getNiveau() { return niveau; }
    public int getExperience() { return experience; }
    public int getPvMax() { return pvMax; }
    public int getPvActuels() { return pvActuels; }
    public int getMagieMax() { return magieMax; }
    public int getMagieActuelle() { return magieActuelle; }
    public String getArmeEquipee() { return armeEquipee; }
    public String getArmureEquipee() { return armureEquipee; }

    // TODO: Implémenter le gain d'XP et la montée de niveau (jusqu'au niveau 5) plus tard
    // TODO: Intégrer les jets d'attaque et de sorts lors de la phase de combat
}
