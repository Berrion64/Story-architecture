package epic.web;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import epic.shared.ReponseApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {
    @ExceptionHandler(ErreurJeu.class)
    public ResponseEntity<ReponseApi<Void>> jeu(ErreurJeu e) {
        return ResponseEntity.status(e.getStatut()).body(ReponseApi.echec(e.getCode().name(), e.getMessage()));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ReponseApi<Void>> corpsInvalide(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(ReponseApi.echec(CodeErreur.PARAMETRE_INVALIDE.name(), "Corps JSON invalide"));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReponseApi<Void>> autre(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ReponseApi.echec(CodeErreur.ERREUR_INTERNE.name(), e.getMessage()));
    }
}
