package combat.domain;

import com.rpg.domaine.heros.Heros;
import rpg.effet.EffetTemporaire;
import rpg.sort.LanceurSort;
import rpg.sort.CibleSort;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class HerosParticipant implements ParticipantAvecInventaire, LanceurSort, rpg.creature.CibleCombat, ParticipantAvecEffets {
    private final Heros heros;
    private final List<ObjetInventaire> inventaire = new ArrayList<>();
    private final List<EffetTemporaire> effets = new ArrayList<>();
    private String armeEquipeeId;
    private String armureEquipeeId;
    private int bonusCAMagique;

    public HerosParticipant(Heros heros) {
        this.heros = Objects.requireNonNull(heros, "Le héros est obligatoire.");
        ajouterEquipementInitial();
    }

    public Heros getHeros() { return heros; }

    private void ajouterEquipementInitial() {
        String arme = heros.getArmeEquipee();
        String cleArme = switch (arme == null ? "" : arme.toLowerCase()) {
            case "épée longue" -> "epee_longue";
            case "arc" -> "arc_court";
            case "bâton" -> "baton";
            case "masse" -> "masse";
            case "dague" -> "dague";
            default -> null;
        };
        if (cleArme != null) {
            ObjetInventaire objet = CatalogueObjets.creerObjet(cleArme);
            inventaire.add(objet);
            armeEquipeeId = objet.getId();
        }

        String armure = heros.getArmureEquipee();
        String cleArmure = switch (armure == null ? "" : armure.toLowerCase()) {
            case "armure de mailles" -> "cotte_mailles";
            case "armure de cuir" -> "armure_cuir";
            default -> null;
        };
        if (cleArmure != null) {
            ObjetInventaire objet = CatalogueObjets.creerObjet(cleArmure);
            inventaire.add(objet);
            armureEquipeeId = objet.getId();
        }
    }

    @Override public String getId() { return heros.getId().toString(); }
    @Override public String getNom() { return heros.getNom().getValeur(); }
    @Override public int getPointsDeVieActuels() { return heros.getPvActuels(); }
    @Override public int getPointsDeVieMax() { return heros.getPvMax(); }
    @Override public int getPointsDeVie() { return heros.getPvActuels(); }
    @Override public int getClasseArmure() { return ParticipantAvecInventaire.super.getClasseArmure() + bonusCAMagique; }
    @Override public int getBonusInitiative() { return heros.getModificateurDexterite(); }
    @Override public EquipeCombat getEquipe() { return EquipeCombat.HEROS; }
    @Override public boolean estCapableDeCombattre() { return !heros.estHorsCombat(); }
    @Override public boolean estActive() { return estCapableDeCombattre(); }
    @Override public void recevoirDegats(int degats) { heros.prendreDegats(degats); }
    @Override public void recevoirSoins(int soins) { heros.soigner(soins); }
    @Override public String getClassePersonnage() { return heros.getClasse().getNom(); }
    @Override public List<ObjetInventaire> getInventaire() { return List.copyOf(inventaire); }
    @Override public void ajouterObjetInventaire(ObjetInventaire objet) {
        Objects.requireNonNull(objet, "L'objet est obligatoire.");
        if (inventaire.size() >= GestionInventaire.MAX_INVENTAIRE) {
            throw new IllegalStateException("Inventaire plein (maximum " + GestionInventaire.MAX_INVENTAIRE + ").");
        }
        inventaire.add(objet);
    }
    @Override public boolean retirerObjetInventaire(ObjetInventaire objet) {
        return inventaire.remove(objet);
    }
    @Override public String getArmeEquipeeId() { return armeEquipeeId; }
    @Override public void setArmeEquipeeId(String id) {
        if (id == null) { armeEquipeeId = null; return; }
        ObjetInventaire arme = trouverObjetPossede(id);
        if (arme.getType() != TypeObjet.ARME) throw new IllegalArgumentException("L'objet équipé doit être une arme.");
        GestionInventaire.verifierClasse(this, arme);
        armeEquipeeId = id;
    }
    @Override public String getArmureEquipeeId() { return armureEquipeeId; }

    public int getModificateurArmeEquipee() {
        if (armeEquipeeId == null) return 0;
        ObjetInventaire arme = inventaire.stream()
                .filter(objet -> objet.getId().equals(armeEquipeeId) && objet.getType() == TypeObjet.ARME)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("L'arme équipée doit être présente dans l'inventaire."));
        String caracteristique = arme.getCaracteristique();
        if ("force".equalsIgnoreCase(caracteristique)) return heros.getCaracteristiques().getModificateurForce();
        if ("dexterite".equalsIgnoreCase(caracteristique)) return heros.getCaracteristiques().getModificateurDexterite();
        throw new IllegalStateException("Caractéristique d'arme non prise en charge : " + caracteristique);
    }

    public int getBonusMaitrise() {
        return heros.getNiveau() >= 5 ? 3 : 2;
    }
    @Override public void setArmureEquipeeId(String id) {
        if (id == null) { armureEquipeeId = null; return; }
        ObjetInventaire armure = trouverObjetPossede(id);
        if (armure.getType() != TypeObjet.ARMURE) throw new IllegalArgumentException("L'objet équipé doit être une armure.");
        GestionInventaire.verifierClasse(this, armure);
        armureEquipeeId = id;
    }

    private ObjetInventaire trouverObjetPossede(String id) {
        return inventaire.stream().filter(o -> o.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("L'objet équipé doit appartenir à l'inventaire."));
    }
    @Override public int getBonusCAMagique() { return bonusCAMagique; }
    @Override public int getPointsMagie() { return heros.getMagieActuelle(); }
    @Override public boolean depenserMagie(int cout) { return heros.depenserMagie(cout); }
    @Override public int getModificateurIntelligence() { return heros.getCaracteristiques().getModificateurIntelligence(); }
    @Override public int getModificateurSagesse() { return heros.getCaracteristiques().getModificateurSagesse(); }

    /** Retire tous les effets temporaires actifs (utilisé lors d'un repos). */
    public void retirerTousLesEffets() {
        effets.clear();
        bonusCAMagique = 0;
    }

    public List<EffetTemporaire> getEffetsActifs() {
        return List.copyOf(effets);
    }

    @Override public void ajouterEffet(EffetTemporaire effet) {
        if (effet == null) throw new IllegalArgumentException("L'effet ne peut pas être null.");
        effets.add(effet);
        recalculerBonusCA();
    }

    @Override public void traiterDebutTourEffets() {
        for (EffetTemporaire effet : List.copyOf(effets)) {
            if (!effet.estTermine()) effet.auDebutTour(this);
        }
        recalculerBonusCA();
    }

    @Override public void traiterFinTourEffets() {
        faireAvancerEffets();
    }

    @Override public boolean estEmpecheDAgir() {
        return effets.stream().anyMatch(e -> !e.estTermine() && e.empecheAction());
    }

    public void faireAvancerEffets() {
        Iterator<EffetTemporaire> iterator = effets.iterator();
        while (iterator.hasNext()) {
            EffetTemporaire effet = iterator.next();
            effet.finTour();
            if (effet.estTermine()) iterator.remove();
        }
        recalculerBonusCA();
    }

    private void recalculerBonusCA() {
        bonusCAMagique = effets.stream().mapToInt(EffetTemporaire::modifierCA).sum();
    }
}
