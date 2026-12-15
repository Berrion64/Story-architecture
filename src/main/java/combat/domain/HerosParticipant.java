package combat.domain;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.ability.Ability;
import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Objet;
import rpg.effet.EffetTemporaire;
import rpg.sort.LanceurSort;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class HerosParticipant implements
        ParticipantAvecInventaire,
        LanceurSort,
        rpg.creature.CibleCombat,
        ParticipantAvecEffets {

    private final Hero heros;
    private final List<EffetTemporaire> effets = new ArrayList<>();
    private int bonusCAMagique;

    public HerosParticipant(Hero heros) {
        this.heros = Objects.requireNonNull(
                heros,
                "Le héros est obligatoire."
        );
    }

    public Hero getHeros() {
        return heros;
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

    @Override
    public int getClasseArmure() {
        return heros.classeArmureBase() + bonusCAMagique;
    }

    @Override
    public int getBonusInitiative() {
        return heros.getModifier(Ability.DEXTERITY);
    }

    @Override
    public EquipeCombat getEquipe() {
        return EquipeCombat.HEROS;
    }

    @Override
    public boolean estCapableDeCombattre() {
        return !heros.isIncapacitated();
    }

    @Override
    public boolean estActive() {
        return estCapableDeCombattre();
    }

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

    @Override
    public List<Objet> getInventaire() {
        return heros.objets();
    }

    @Override
    public void ajouterObjetInventaire(Objet objet) {
        heros.ajouterObjet(objet);
    }

    @Override
    public boolean retirerObjetInventaire(Objet objet) {
        if (heros.objets().stream()
                .noneMatch(o -> o.id().equals(objet.id()))) {
            return false;
        }

        heros.retirerObjet(objet.id());
        return true;
    }

    @Override
    public String getArmeEquipeeId() {
        return heros.armeEquipee()
                .map(Arme::id)
                .orElse(null);
    }

    @Override
    public String getArmureEquipeeId() {
        return heros.armureEquipee()
                .map(Armure::id)
                .orElse(null);
    }

    @Override
    public void setArmeEquipeeId(String id) {
        if (id == null) {
            heros.desequiperArme();
            return;
        }

        Objet objet = heros.trouverObjet(id);

        if (!(objet instanceof Arme arme)) {
            throw new IllegalArgumentException(
                    "L'objet équipé doit être une arme."
            );
        }

        heros.equiper(arme);
    }

    @Override
    public void setArmureEquipeeId(String id) {
        if (id == null) {
            heros.desequiperArmure();
            return;
        }

        Objet objet = heros.trouverObjet(id);

        if (!(objet instanceof Armure armure)) {
            throw new IllegalArgumentException(
                    "L'objet équipé doit être une armure."
            );
        }

        heros.equiper(armure);
    }

    public int getModificateurArmeEquipee() {
        return heros.armeEquipee()
                .map(arme -> switch (arme.caracteristique()) {
                    case FORCE ->
                            heros.getModifier(Ability.STRENGTH);
                    case DEXTERITE ->
                            heros.getModifier(Ability.DEXTERITY);
                    default -> throw new IllegalStateException(
                            "Caractéristique d'arme non prise en charge."
                    );
                })
                .orElse(0);
    }

    public int getBonusMaitrise() {
        return heros.getLevel() >= 5 ? 3 : 2;
    }

    @Override
    public int getBonusCAMagique() {
        return bonusCAMagique;
    }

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

    public void retirerTousLesEffets() {
        effets.clear();
        bonusCAMagique = 0;
    }

    public List<EffetTemporaire> getEffetsActifs() {
        return List.copyOf(effets);
    }

    @Override
    public void ajouterEffet(EffetTemporaire effet) {
        if (effet == null) {
            throw new IllegalArgumentException(
                    "L'effet ne peut pas être null."
            );
        }

        effets.add(effet);
        recalculerBonusCA();
    }

    @Override
    public void traiterDebutTourEffets() {
        for (EffetTemporaire effet : List.copyOf(effets)) {
            if (!effet.estTermine()) {
                effet.auDebutTour(this);
            }
        }

        recalculerBonusCA();
    }

    @Override
    public void traiterFinTourEffets() {
        faireAvancerEffets();
    }

    @Override
    public boolean estEmpecheDAgir() {
        return effets.stream()
                .anyMatch(e -> !e.estTermine() && e.empecheAction());
    }

    public void faireAvancerEffets() {
        Iterator<EffetTemporaire> iterator = effets.iterator();

        while (iterator.hasNext()) {
            EffetTemporaire effet = iterator.next();

            effet.finTour();

            if (effet.estTermine()) {
                iterator.remove();
            }
        }

        recalculerBonusCA();
    }

    private void recalculerBonusCA() {
        bonusCAMagique = effets.stream()
                .mapToInt(EffetTemporaire::modifierCA)
                .sum();
    }
}