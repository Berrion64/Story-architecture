package epic.application.inventaire;

import epic.domain.heros.DepotHeros;
import epic.domain.heros.Equipement;
import epic.domain.heros.Heros;
import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Equipable;
import epic.domain.heros.HerosHorsCombatException;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import java.util.Optional;

/** H7: équiper est permis pendant une partie tant que le héros est vivant. */
public final class EquiperArmeOuArmure {
    private final DepotHeros heros;
    private final DepotParties parties;
    private final Journal journal;
    private final Equipement equipement;

    public EquiperArmeOuArmure(DepotHeros heros, DepotParties parties, Journal journal, Equipement equipement) {
        this.heros = heros; this.parties = parties; this.journal = journal; this.equipement = equipement;
    }
    public ObjetOutput arme(String herosId, String objetId) { return equiper(herosId, objetId, true); }
    public ObjetOutput armure(String herosId, String objetId) { return equiper(herosId, objetId, false); }
    private ObjetOutput equiper(String herosId, String objetId, boolean arme) {
        Heros heros = this.heros.obtenirHeros(herosId);
        if (heros.estHorsCombat()) throw new HerosHorsCombatException(heros.getNom(), "changer d'équipement");
        Equipable objet = arme ? equipement.equiperArme(heros, objetId) : equipement.equiperArmure(heros, objetId);
        parties.trouverPartieDuHeros(herosId).ifPresent(p -> journal.logEvenement(p.getId(), heros.getNom()+" équipe "+objet.nom()));
        return ObjetOutput.de(objet);
    }
}
