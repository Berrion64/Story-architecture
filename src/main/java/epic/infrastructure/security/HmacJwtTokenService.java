package epic.infrastructure.security;

import epic.application.player.session.TokenService;
import epic.domain.player.identity.PlayerId;
import jakarta.json.Json;
import jakarta.json.JsonObject;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public final class HmacJwtTokenService implements TokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secret;

    public HmacJwtTokenService() {
        this(randomSecret());
    }

    public HmacJwtTokenService(byte[] secret) {
        if (secret == null || secret.length < 32) {
            throw new IllegalArgumentException("Secret must be at least 32 bytes");
        }
        this.secret = secret.clone();
    }

    private static byte[] randomSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

    @Override
    public String issue(PlayerId playerId) {
        String encodedHeader = encode(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String payloadJson = Json.createObjectBuilder()
                .add("sub", playerId.toString())
                .add("jti", UUID.randomUUID().toString())
                .build()
                .toString();
        String encodedPayload = encode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = encode(sign(signingInput));
        return signingInput + "." + signature;
    }

    @Override
    public Optional<PlayerId> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        try {
            String signingInput = parts[0] + "." + parts[1];
            byte[] expectedSignature = sign(signingInput);
            byte[] actualSignature = URL_DECODER.decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSignature, actualSignature)) {
                return Optional.empty();
            }
            String payloadJson = new String(URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
            try (var reader = Json.createReader(new StringReader(payloadJson))) {
                JsonObject payload = reader.readObject();
                String subject = payload.getString("sub", null);
                if (subject == null) {
                    return Optional.empty();
                }
                return Optional.of(PlayerId.from(subject));
            }
        } catch (RuntimeException invalid) {
            return Optional.empty();
        }
    }

    private byte[] sign(String input) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            return mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Unable to compute HMAC signature", error);
        }
    }

    private static String encode(byte[] bytes) {
        return URL_ENCODER.encodeToString(bytes);
    }
}
