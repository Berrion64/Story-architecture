package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.*;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.hero.identity.HeroId;

/** H7: équiper est permis pendant une partie tant que le héros est vivant. */
public final class EquiperArmeOuArmure {
    private final HeroRepository heros;
    private final DepotParties parties;
    private final Journal journal;
    private final Equipement equipement;

    public EquiperArmeOuArmure(HeroRepository heros, DepotParties parties, Journal journal, Equipement equipement) {
        this.heros = heros; this.parties = parties; this.journal = journal; this.equipement = equipement;
    }
    public ObjetOutput arme(String herosId, String objetId) { return equiper(herosId, objetId, true); }
    public ObjetOutput armure(String herosId, String objetId) { return equiper(herosId, objetId, false); }
    private ObjetOutput equiper(String herosId, String objetId, boolean arme) {
        HeroId id = HeroId.from(herosId);
        Hero heros = this.heros.getByIdOrThrow(id);
        if (heros.isIncapacitated()) throw new HerosHorsCombatException(heros.getName(), "changer d'équipement");
        Equipable objet = arme ? equipement.equiperArme(heros, objetId) : equipement.equiperArmure(heros, objetId);
        parties.trouverPartieDuHeros(herosId).ifPresent(p -> journal.logEvenement(p.getId(), heros.getName()+" équipe "+objet.nom()));
        return ObjetOutput.de(objet);
    }

}
