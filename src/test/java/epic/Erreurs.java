package epic;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertThrows;

final class Erreurs {
    private Erreurs() {}

    static CodeErreur codeDe(Executable action) {
        return assertThrows(ErreurJeu.class, action).getCode();
    }
}
