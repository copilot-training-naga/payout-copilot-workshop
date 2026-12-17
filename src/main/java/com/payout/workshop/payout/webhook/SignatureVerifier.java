package com.payout.workshop.payout.webhook;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

/**
 * LAB TASK (Tier 1): implement HMAC-SHA256 verification of the raw webhook body
 * against the `Payout-Transmission-Sig` header, using WebhookProperties#getSecret().
 *
 * Requirements (see .github/instructions/payout-webhook.instructions.md):
 *  - Use HMAC-SHA256 over the exact raw request body bytes.
 *  - Compare digests using a constant-time comparison (MessageDigest.isEqual),
 *    never String#equals or Arrays.equals.
 *  - Return false (do not throw) for a missing/blank signature header.
 */
@Component
public class SignatureVerifier {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec secretKey;
    private final ThreadLocal<Mac> macs;

    public SignatureVerifier(WebhookProperties webhookProperties) {
        this.secretKey = new SecretKeySpec(
                webhookProperties.getSecret().getBytes(StandardCharsets.UTF_8), ALGORITHM);
        this.macs = ThreadLocal.withInitial(this::newMac);
    }

    public boolean verify(String rawBody, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            return false;
        }

        byte[] suppliedDigest;
        try {
            suppliedDigest = HexFormat.of().parseHex(signatureHeader);
        } catch (IllegalArgumentException exception) {
            return false;
        }

        byte[] expectedDigest = macs.get().doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
        return MessageDigest.isEqual(expectedDigest, suppliedDigest);
    }

    private Mac newMac() {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKey);
            return mac;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to initialize webhook signature verifier", exception);
        }
    }
}
