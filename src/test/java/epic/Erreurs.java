package epic;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Raccourci de test : exécute une action qui doit échouer et retourne le code d'erreur du jeu. */
final class Erreurs {
    private Erreurs() {}

    static CodeErreur codeDe(Executable action) {
        return assertThrows(ErreurJeu.class, action).getCode();
    }
}
