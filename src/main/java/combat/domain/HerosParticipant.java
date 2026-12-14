package combat.domain;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.ability.Ability;
import rpg.effet.EffetTemporaire;
import rpg.sort.LanceurSort;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class HerosParticipant implements ParticipantAvecInventaire, LanceurSort, rpg.creature.CibleCombat, ParticipantAvecEffets {
    private final Hero heros;
    private final List<ObjetInventaire> inventaire = new ArrayList<>();
    private final List<EffetTemporaire> effets = new ArrayList<>();
    private String armeEquipeeId;
    private String armureEquipeeId;
    private int bonusCAMagique;

    public HerosParticipant(Hero heros) {
        this.heros = Objects.requireNonNull(heros, "Le héros est obligatoire.");
        ajouterEquipementInitial();
    }

    public Hero getHeros() {
        return heros;
    }
    private void ajouterEquipementInitial() {
        String cleArme = switch (heros.getInitialEquipment().weaponId()) {
            case "longsword" -> "epee_longue";
            case "bow" -> "arc_court";
            case "staff" -> "baton";
            case "mace" -> "masse";
            case "dagger" -> "dague";
            default -> throw new IllegalArgumentException("Arme initiale inconnue");
        };

        ObjetInventaire arme = CatalogueObjets.creerObjet(cleArme);
        inventaire.add(arme);
        armeEquipeeId = arme.getId();

        heros.getInitialEquipment().armorId().ifPresent(armorId -> {
            String cleArmure = switch (armorId) {
                case "chain-mail" -> "cotte_mailles";
                case "leather-armor" -> "armure_cuir";
                default -> throw new IllegalArgumentException("Armure initiale inconnue");
            };

            ObjetInventaire armure = CatalogueObjets.creerObjet(cleArmure);
            inventaire.add(armure);
            armureEquipeeId = armure.getId();
        });
    }

    @Override
    public String getId() {
        return heros.getId().toString();
    }
    @Override
    public String getNom() {
        return heros.getName().value();
    }
    @Override
    public int getPointsDeVieActuels() {
        return heros.getHitPoints().current();
    }
    @Override
    public int getPointsDeVieMax() {
        return heros.getHitPoints().max();
    }
    @Override
    public int getPointsDeVie() {
        return heros.getHitPoints().current();
    }
    @Override public int getClasseArmure() { return ParticipantAvecInventaire.super.getClasseArmure() + bonusCAMagique; }
    @Override
    public int getBonusInitiative() {
        return heros.getModifier(Ability.DEXTERITY);
    }
    @Override public EquipeCombat getEquipe() { return EquipeCombat.HEROS; }
    @Override
    public boolean estCapableDeCombattre() {
        return !heros.isIncapacitated();
    }
    @Override public boolean estActive() { return estCapableDeCombattre(); }
    @Override
    public void recevoirDegats(int degats) {
        heros.takeDamage(degats);
    }
    @Override
    public void recevoirSoins(int soins) {
        heros.heal(soins);
    }
    @Override
    public String getClassePersonnage() {
        return switch (heros.getHeroClass()) {
            case WARRIOR -> "Guerrier";
            case RANGER -> "Rôdeur";
            case MAGE -> "Mage";
            case CLERIC -> "Clerc";
        };
    }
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

    @Override
    public void setArmureEquipeeId(String id) {
        if (id == null) {
            armureEquipeeId = null;
            return;
        }

        ObjetInventaire armure = trouverObjetPossede(id);

        if (armure.getType() != TypeObjet.ARMURE) {
            throw new IllegalArgumentException(
                    "L'objet équipé doit être une armure."
            );
        }

        GestionInventaire.verifierClasse(this, armure);
        armureEquipeeId = id;
    }

    @Override public void setArmeEquipeeId(String id) {
        if (id == null) { armeEquipeeId = null; return; }
        ObjetInventaire arme = trouverObjetPossede(id);
        if (arme.getType() != TypeObjet.ARME) throw new IllegalArgumentException("L'objet équipé doit être une arme.");
        GestionInventaire.verifierClasse(this, arme);
        armeEquipeeId = id;
    }
    @Override public String getArmureEquipeeId() { return armureEquipeeId; }

    public int getModificateurArmeEquipee() {
        if (armeEquipeeId == null) {
            return 0;
        }

        ObjetInventaire arme = inventaire.stream()
                .filter(objet -> objet.getId().equals(armeEquipeeId)
                        && objet.getType() == TypeObjet.ARME)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "L'arme équipée doit être présente dans l'inventaire."
                ));

        String caracteristique = arme.getCaracteristique();

        if ("force".equalsIgnoreCase(caracteristique)) {
            return heros.getModifier(Ability.STRENGTH);
        }

        if ("dexterite".equalsIgnoreCase(caracteristique)) {
            return heros.getModifier(Ability.DEXTERITY);
        }

        throw new IllegalStateException(
                "Caractéristique d'arme non prise en charge : " + caracteristique
        );
    }

    public int getBonusMaitrise() {
        return heros.getLevel() >= 5 ? 3 : 2;
    }

    private ObjetInventaire trouverObjetPossede(String id) {
        return inventaire.stream().filter(o -> o.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("L'objet équipé doit appartenir à l'inventaire."));
    }
    @Override public int getBonusCAMagique() { return bonusCAMagique; }
    @Override
    public int getPointsMagie() {
        return heros.getMagicPoints().current();
    }
    @Override
    public boolean depenserMagie(int cout) {
        return heros.spendMagic(cout);
    }
    @Override
    public int getModificateurIntelligence() {
        return heros.getModifier(Ability.INTELLIGENCE);
    }
    @Override
    public int getModificateurSagesse() {
        return heros.getModifier(Ability.WISDOM);
    }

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
