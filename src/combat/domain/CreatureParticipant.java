package combat.domain;

import rpg.creature.CibleCombat;
import rpg.creature.Creature;
import rpg.effet.EffetTemporaire;
import rpg.sort.CibleSort;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class CreatureParticipant implements Participant, CibleCombat, CibleSort, ParticipantAvecEffets {
    private final String id;
    private final Creature creature;
    private final List<EffetTemporaire> effets = new ArrayList<>();
    private int bonusCAMagique;

    public CreatureParticipant(Creature creature) {
        this.creature = Objects.requireNonNull(creature, "La créature est obligatoire.");
        this.id = "creature-" + UUID.randomUUID();
    }

    public Creature getCreature() { return creature; }
    @Override public String getId() { return id; }
    @Override public String getNom() { return creature.getNom(); }
    @Override public int getPointsDeVieActuels() { return creature.getPointsDeVie(); }
    @Override public int getPointsDeVie() { return creature.getPointsDeVie(); }
    @Override public int getPointsDeVieMax() { return creature.getPointsDeVieMax(); }
    @Override public int getClasseArmure() { return creature.getClasseArmure() + bonusCAMagique; }
    @Override public int getBonusInitiative() { return creature.getBonusInitiative(); }
    @Override public EquipeCombat getEquipe() { return EquipeCombat.CREATURES; }
    @Override public boolean estCapableDeCombattre() { return creature.estVivante(); }
    @Override public boolean estActive() { return estCapableDeCombattre(); }
    @Override public void recevoirDegats(int degats) { creature.recevoirDegats(degats); }
    @Override public void recevoirSoins(int soins) { creature.recevoirSoins(soins); }
    @Override public int getBonusCAMagique() { return bonusCAMagique; }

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
        Iterator<EffetTemporaire> iterator = effets.iterator();
        while (iterator.hasNext()) {
            EffetTemporaire effet = iterator.next();
            effet.finTour();
            if (effet.estTermine()) iterator.remove();
        }
        recalculerBonusCA();
    }

    @Override public boolean estEmpecheDAgir() {
        return effets.stream().anyMatch(e -> !e.estTermine() && e.empecheAction());
    }

    private void recalculerBonusCA() {
        bonusCAMagique = effets.stream().filter(e -> !e.estTermine()).mapToInt(EffetTemporaire::modifierCA).sum();
    }
}
