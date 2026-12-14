package epic;

import epic.api.erreur.ErreurInattendueMapper;
import epic.api.erreur.ErreurJeuMapper;
import epic.api.erreur.ErrorResponse;
import epic.domain.erreur.CodeErreur;
import epic.domain.heros.InventairePleinException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErreurJeuMapperTest {

    @Test void uneErreurDuJeuDevientUneReponseJsonAvecLeBonStatut() {
        Response reponse = new ErreurJeuMapper().toResponse(new InventairePleinException(10));

        assertEquals(409, reponse.getStatus());
        ErrorResponse erreur = (ErrorResponse) reponse.getEntity();
        assertEquals("INVENTAIRE_PLEIN", erreur.error());
        assertEquals("Inventaire plein (maximum 10 objets)", erreur.description());
    }

    @Test void chaqueCodeDuDomaineCorrespondAUnStatutDErreurDuClient() {
        for (CodeErreur code : CodeErreur.values()) {
            int statut = ErreurJeuMapper.statutDe(code).getStatusCode();

            assertTrue(statut >= 400 && statut < 500, code + " a un statut invalide : " + statut);
        }
    }

    @Test void lesTroisPairesQuOnConfondSontRespectees() {
        assertEquals(400, ErreurJeuMapper.statutDe(CodeErreur.PARAMETRE_INVALIDE).getStatusCode());
        assertEquals(404, ErreurJeuMapper.statutDe(CodeErreur.HEROS_INTROUVABLE).getStatusCode());
        assertEquals(409, ErreurJeuMapper.statutDe(CodeErreur.ACTION_INTERDITE_EN_COMBAT).getStatusCode());
        assertEquals(422, ErreurJeuMapper.statutDe(CodeErreur.EQUIPEMENT_INCOMPATIBLE).getStatusCode());
    }

    @Test void uneErreurInattendueNeRevelePasLesDetailsInternes() {
        Response reponse = new ErreurInattendueMapper()
                .toResponse(new IllegalStateException("NullPointerException at epic.secret.Classe.ligne42"));

        assertEquals(500, reponse.getStatus());
        ErrorResponse erreur = (ErrorResponse) reponse.getEntity();
        assertEquals("ERREUR_INTERNE", erreur.error());
        assertFalse(erreur.description().contains("secret"));
    }

    @Test void unRejetDeJerseyGardeSonStatut_auLieuDeDevenirUneErreur500() {
        assertEquals(404, new ErreurInattendueMapper().toResponse(new NotFoundException()).getStatus());
    }
}
