package com.payout.workshop.payout.webhook;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

class SignatureVerifierTest {

    private static final String SECRET = "test-secret";

    private final SignatureVerifier verifier = new SignatureVerifier(properties());

    @Test
    void verifiesSignatureAgainstExactRawBodyBytes() throws Exception {
        byte[] body = { (byte) 0xc3, (byte) 0x28 };

        assertThat(verifier.verify(body, sign(body))).isTrue();
    }

    @Test
    void rejectsMissingBlankAndMalformedSignatures() {
        byte[] body = "{}".getBytes(StandardCharsets.UTF_8);

        assertThat(verifier.verify(body, null)).isFalse();
        assertThat(verifier.verify(body, "  ")).isFalse();
        assertThat(verifier.verify(body, "not-hex")).isFalse();
        assertThat(verifier.verify(body, "00".repeat(32))).isFalse();
    }

    private static WebhookProperties properties() {
        WebhookProperties properties = new WebhookProperties();
        properties.setSecret(SECRET);
        return properties;
    }

    private static String sign(byte[] body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(body));
    }
}
