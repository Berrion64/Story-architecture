package epic.domain.player.security;

public record RawPassword(String value) {

    public static final int MIN_LENGTH = 8;

    public RawPassword {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (value.length() < MIN_LENGTH) {
            throw new PasswordTooShortException();
        }
    }

    @Override
    public String toString() {
        return "[PROTECTED]";
    }
}
