package epic;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import epic.shared.ReponseApi;
import epic.web.GestionErreurs;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Gestion des erreurs (§18 du PDF) : réponse compréhensible, sans détails techniques internes. */
class GestionErreursTest {
    private final GestionErreurs gestion = new GestionErreurs();

    @Test void uneErreurDuJeu_utiliseLeStatutHttpDeSonCode_etExpliqueLeProbleme() {
        ResponseEntity<ReponseApi<Void>> reponse =
                gestion.erreurDuJeu(new ErreurJeu(CodeErreur.INVENTAIRE_PLEIN, "Inventaire plein (maximum 10 objets)"));

        assertEquals(409, reponse.getStatusCode().value());
        assertFalse(reponse.getBody().succes());
        assertNull(reponse.getBody().donnees());
        assertEquals("INVENTAIRE_PLEIN", reponse.getBody().erreur().code());
        assertEquals("Inventaire plein (maximum 10 objets)", reponse.getBody().erreur().message());
    }

    @Test void chaqueCodeDErreurADesStatutHttpValide() {
        for (CodeErreur code : CodeErreur.values()) {
            int statut = code.getStatutHttp();

            assertTrue(statut >= 400 && statut <= 599, code + " a un statut invalide : " + statut);
        }
    }

    @Test void uneErreurInattendue_neRevelePasLesDetailsInternes() {
        ResponseEntity<ReponseApi<Void>> reponse =
                gestion.autre(new IllegalStateException("NullPointerException at epic.secret.Classe.ligne42"));

        assertEquals(500, reponse.getStatusCode().value());
        assertEquals("ERREUR_INTERNE", reponse.getBody().erreur().code());
        assertFalse(reponse.getBody().erreur().message().contains("secret"));
    }

    @Test void unRejetDeSpring_garde_sonStatutHttp_au_lieuDeDevenirUneErreur500() {
        ResponseEntity<ReponseApi<Void>> reponse = gestion.autre(new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertEquals(404, reponse.getStatusCode().value());
        assertEquals("REQUETE_INVALIDE", reponse.getBody().erreur().code());
    }
}
