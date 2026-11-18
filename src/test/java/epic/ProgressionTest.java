package epic;

import epic.domaineE.Catalogue;
import epic.domaineE.Journal;
import epic.domaineE.Progression;
import epic.domaineE.Recompenses;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.modele.TypeObjet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProgressionTest {
    @BeforeEach void init() { Journal.vider(); }

    @Test void xpDivisionEntiereEgale() {
        List<Heros> g = List.of(HerosMock.creer(), HerosMock.creer(), HerosMock.creer());
        var r = Progression.distribuerXP(g, 100, null);
        assertEquals(33, r.get(0).xpGagne());
        assertEquals(33, g.get(2).getXp());
    }

    @Test void tableNiveaux1a5_plafonneA5() {
        assertEquals(1, Progression.niveauPourXP(0));
        assertEquals(1, Progression.niveauPourXP(99));
        assertEquals(2, Progression.niveauPourXP(100));
        assertEquals(5, Progression.niveauPourXP(1000));
        assertEquals(5, Progression.niveauPourXP(99999));
    }

    @Test void monteeDeNiveau_pvMaxAugmentent() {          // Guerrier CON 14 : +6 +2
        Heros h = HerosMock.creer();
        h.setPvMax(12); h.setPvActuels(5);
        var r = Progression.distribuerXP(List.of(h), 100, null);
        assertEquals(2, h.getNiveau());
        assertEquals(20, h.getPvMax());
        assertEquals(13, h.getPvActuels());
        assertEquals(1, r.get(0).niveauxGagnes().size());
    }

    @Test void plusieursNiveauxDUnCoup() {
        Heros h = HerosMock.creer();
        Progression.distribuerXP(List.of(h), 600, null);
        assertEquals(4, h.getNiveau());
    }

    @Test void recompenses_xpEtButin_journalises_uneSeuleFois() {
        List<Heros> g = List.of(HerosMock.creer(), HerosMock.creer());
        Partie p = new Partie("p1", List.of());
        Rencontre r = new Rencontre("r1", "Patrouille gobeline", 100, List.of("potion_soin"));
        var res = Recompenses.recuperer(p, r, g);
        assertEquals(50, g.get(0).getXp());
        assertEquals(1, res.butin().size());
        assertTrue(Journal.getJournal("p1").size() >= 3);
        var e = assertThrows(ErreurJeu.class, () -> Recompenses.recuperer(p, r, g));
        assertEquals(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, e.getCode());
    }

    @Test void butin_sauteUnInventairePlein() {
        Heros plein = HerosMock.creer();
        for (int i = 0; i < Catalogue.MAX_INVENTAIRE; i++)
            plein.getInventaire().add(new Objet("x" + i, "x", TypeObjet.ARME, "x", null, null, null, null, null));
        Heros libre = HerosMock.creer();
        var res = Recompenses.recuperer(new Partie("p2", List.of()), new Rencontre("r", "R", 0, List.of("dague")),
                List.of(plein, libre));
        assertEquals(libre.getId(), res.butin().get(0).herosId());
    }
}
