package epic;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertThrows;

final class Erreurs {
    private Erreurs() {}

    static CodeErreur codeDe(Executable action) {
        return assertThrows(ErreurJeu.class, action).getCode();
    }
}
