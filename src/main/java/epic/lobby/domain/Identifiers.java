package epic.lobby.domain;

final class Identifiers {
    private Identifiers() {}

    static String require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new InvalidIdentifierException(name);
        }
        return value;
    }
}
