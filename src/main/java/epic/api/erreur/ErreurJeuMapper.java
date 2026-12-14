package epic.api.erreur;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.EnumMap;
import java.util.Map;

public class ErreurJeuMapper implements ExceptionMapper<ErreurJeu> {
    private static final Response.StatusType UNPROCESSABLE = StatutRegleDuJeu.UNPROCESSABLE_CONTENT;
    private static final Map<CodeErreur, Response.StatusType> STATUTS = new EnumMap<>(Map.ofEntries(
            Map.entry(CodeErreur.PARAMETRE_INVALIDE, Status.BAD_REQUEST),
            Map.entry(CodeErreur.TYPE_OBJET_INVALIDE, Status.BAD_REQUEST),
            Map.entry(CodeErreur.NOM_INVALIDE, Status.BAD_REQUEST),
            Map.entry(CodeErreur.CARACTERISTIQUE_INVALIDE, Status.BAD_REQUEST),
            Map.entry(CodeErreur.HEROS_INTROUVABLE, Status.NOT_FOUND),
            Map.entry(CodeErreur.PARTIE_INTROUVABLE, Status.NOT_FOUND),
            Map.entry(CodeErreur.OBJET_INTROUVABLE, Status.NOT_FOUND),
            Map.entry(CodeErreur.BUTIN_INTROUVABLE, Status.NOT_FOUND),
            Map.entry(CodeErreur.INVENTAIRE_PLEIN, Status.CONFLICT),
            Map.entry(CodeErreur.ACTION_INTERDITE_EN_COMBAT, Status.CONFLICT),
            Map.entry(CodeErreur.HEROS_HORS_COMBAT, Status.CONFLICT),
            Map.entry(CodeErreur.PARTIE_TERMINEE, Status.CONFLICT),
            Map.entry(CodeErreur.RENCONTRE_NON_REMPORTEE, Status.CONFLICT),
            Map.entry(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, Status.CONFLICT),
            Map.entry(CodeErreur.EQUIPEMENT_INCOMPATIBLE, UNPROCESSABLE),
            Map.entry(CodeErreur.MAGIE_INSUFFISANTE, UNPROCESSABLE),
            Map.entry(CodeErreur.HEROS_HORS_GROUPE, Status.CONFLICT),
            Map.entry(CodeErreur.HERO_NOT_IN_GAME, Status.CONFLICT),
            Map.entry(CodeErreur.TARGET_NOT_IN_SAME_GAME, Status.CONFLICT),
            Map.entry(CodeErreur.TARGET_OUT_OF_COMBAT, Status.CONFLICT),
            Map.entry(CodeErreur.TARGET_NOT_FOUND, Status.NOT_FOUND),
            Map.entry(CodeErreur.INVALID_TARGET, UNPROCESSABLE)));

    public static Response.StatusType statutDe(CodeErreur code) {
        return STATUTS.getOrDefault(code, UNPROCESSABLE);
    }

    @Override
    public Response toResponse(ErreurJeu erreur) {
        return new ApiError(statutDe(erreur.getCode()), erreur.getCode().name()).versReponse(erreur.getMessage());
    }
}
