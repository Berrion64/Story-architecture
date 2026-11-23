package epic.web;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import epic.shared.ReponseApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Transforme toute erreur en réponse JSON compréhensible par le client, SANS exposer les détails techniques
 * internes du serveur (§18 du PDF).
 */
@RestControllerAdvice
public class GestionErreurs {
    private static final Logger LOG = LoggerFactory.getLogger(GestionErreurs.class);

    @ExceptionHandler(ErreurJeu.class)
    public ResponseEntity<ReponseApi<Void>> erreurDuJeu(ErreurJeu erreur) {
        return reponse(erreur.getCode(), erreur.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ReponseApi<Void>> corpsInvalide(HttpMessageNotReadableException erreur) {
        return reponse(CodeErreur.PARAMETRE_INVALIDE, "Corps de la requête absent ou JSON invalide");
    }

    /** Toute autre erreur : requête rejetée par Spring (URL inconnue, méthode non permise…) ou bogue interne. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReponseApi<Void>> autre(Exception erreur) {
        if (erreur instanceof ErrorResponse rejetSpring) {
            return reponse(rejetSpring.getStatusCode().value(), CodeErreur.REQUETE_INVALIDE, "Requête invalide");
        }
        LOG.error("Erreur interne", erreur);
        return reponse(CodeErreur.ERREUR_INTERNE, "Une erreur interne est survenue");
    }

    private static ResponseEntity<ReponseApi<Void>> reponse(CodeErreur code, String message) {
        return reponse(code.getStatutHttp(), code, message);
    }

    private static ResponseEntity<ReponseApi<Void>> reponse(int statut, CodeErreur code, String message) {
        return ResponseEntity.status(statut).body(ReponseApi.echec(code.name(), message));
    }
}
