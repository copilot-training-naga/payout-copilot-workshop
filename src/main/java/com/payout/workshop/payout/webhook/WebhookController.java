package com.payout.workshop.payout.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payout.workshop.payout.dto.PayoutWebhookPayload;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Verifies and deduplicates webhook deliveries before dispatching them for
 * asynchronous processing. The request bytes are reused for signature
 * verification and JSON parsing without an intermediate String conversion.
 */
@RestController
public class WebhookController {

    private final SignatureVerifier signatureVerifier;
    private final IdempotencyService idempotencyService;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    public WebhookController(SignatureVerifier signatureVerifier,
                              IdempotencyService idempotencyService,
                              ApplicationEventPublisher eventPublisher,
                              ObjectMapper objectMapper) {
        this.signatureVerifier = signatureVerifier;
        this.idempotencyService = idempotencyService;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/webhooks/payout-status")
    public ResponseEntity<Void> receivePayoutStatus(
            @RequestHeader(value = "Payout-Transmission-Sig", required = false) String signature,
            @RequestBody byte[] rawBody) throws IOException {
        if (!signatureVerifier.verify(rawBody, signature)) {
            return ResponseEntity.status(401).build();
        }

        PayoutWebhookPayload payload = objectMapper.readValue(rawBody, PayoutWebhookPayload.class);
        if (!idempotencyService.tryAcquire(payload.eventId())) {
            return ResponseEntity.ok().build();
        }

        eventPublisher.publishEvent(new PayoutStatusReceivedEvent(payload));
        return ResponseEntity.ok().build();
    }
}
