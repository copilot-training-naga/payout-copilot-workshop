package com.payout.workshop.payout.webhook;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.assertj.core.api.Assertions.assertThat;

class SignatureVerifierTest {

    private static final String SECRET = "test-secret";
    private static final String BODY = "{\"eventId\":\"evt-123\"}";

    private SignatureVerifier signatureVerifier;

    @BeforeEach
    void setUp() {
        WebhookProperties properties = new WebhookProperties();
        properties.setSecret(SECRET);
        signatureVerifier = new SignatureVerifier(properties);
    }

    @Test
    void verifiesValidSignatureAcrossRepeatedCalls() throws Exception {
        String signature = sign(BODY);

        assertThat(signatureVerifier.verify(BODY, signature)).isTrue();
        assertThat(signatureVerifier.verify(BODY, signature)).isTrue();
    }

    @Test
    void rejectsMissingBlankMalformedAndIncorrectSignatures() throws Exception {
        String signature = sign(BODY);

        assertThat(signatureVerifier.verify(BODY, null)).isFalse();
        assertThat(signatureVerifier.verify(BODY, "  ")).isFalse();
        assertThat(signatureVerifier.verify(BODY, "not-hex")).isFalse();
        assertThat(signatureVerifier.verify(BODY, sign(BODY + " "))).isFalse();
        assertThat(signatureVerifier.verify(BODY, HexFormat.of().formatHex(new byte[32]))).isFalse();
        assertThat(signatureVerifier.verify(BODY, signature.substring(2))).isFalse();
    }

    private String sign(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }
}
