package epic.hero.domain;

import java.util.Arrays;

public class UnknownOptionException extends DomainException {
    private static final long serialVersionUID = 1L;

    private UnknownOptionException(String message) {
        super(message);
    }

    public static UnknownOptionException among(String option, String value, Enum<?>[] allowed) {
        String allowedNames = String.join(", ", Arrays.stream(allowed).map(Enum::name).toList());
        return new UnknownOptionException("Valeur inconnue pour " + option + " : « " + value
                + " » (valeurs permises : " + allowedNames + ").");
    }
}
