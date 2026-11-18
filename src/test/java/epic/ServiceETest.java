package epic;

import epic.domaineE.DepotsMemoire;
import epic.domaineE.ServiceE;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceETest {
    DepotsMemoire depots;
    ServiceE service;
    Heros h;

    @BeforeEach void init() {
        depots = new DepotsMemoire();
        service = new ServiceE(depots);
        h = depots.sauver(HerosMock.creer());
        depots.sauver(new Partie("p1", List.of(h.getId())));
    }

    private CodeErreur code(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ErreurJeu.class, e).getCode();
    }

    @Test void herosInconnu() {
        assertEquals(CodeErreur.HEROS_INTROUVABLE, code(() -> service.consulterInventaire("nope")));
    }

    @Test void ajoutPuisConsultation() {
        service.ajouterObjet(h.getId(), "dague");
        assertEquals(1, service.consulterInventaire(h.getId()).taille());
    }

    @Test void parametreManquant() {
        assertEquals(CodeErreur.PARAMETRE_INVALIDE, code(() -> service.ajouterObjet(h.getId(), " ")));
    }

    @Test void reposRefuseEnCombatPuisOk() {
        depots.getPartie("p1").setCombatActifId("c1");
        assertEquals(CodeErreur.REPOS_INTERDIT_EN_COMBAT, code(() -> service.repos("p1")));
        depots.getPartie("p1").setCombatActifId(null);
        assertEquals(1, service.repos("p1").size());
        assertFalse(service.consulterJournal("p1").isEmpty());
    }

    @Test void equiperViaService() {
        var arme = service.ajouterObjet(h.getId(), "epee_longue");
        service.equiper(h.getId(), arme.id());
        assertEquals(arme.id(), h.getArmeEquipeeId());
    }
}
