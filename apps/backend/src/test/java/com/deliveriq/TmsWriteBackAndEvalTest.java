package com.deliveriq;

import com.deliveriq.common.LogRedactor;
import com.deliveriq.outcome.OutcomeType;
import com.deliveriq.policy.PolicyValidationService;
import com.deliveriq.reminder.ReminderService;
import com.deliveriq.timeline.TimelineService;
import com.deliveriq.tms.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TmsWriteBackAndEvalTest {

    @Test
    void lostWriteResponseReconcilesWithoutDuplicateWrite() {
        AtomicInteger writeCalls = new AtomicInteger(0);
        TimelineService timeline = new TimelineService();

        TmsWriteBackService service = new TmsWriteBackService(new TmsWriteBackService.Transport() {
            @Override
            public TmsClient.TmsWriteResult write(TmsAction action, String awb, String apiKeyOverride) {
                writeCalls.incrementAndGet();
                // Simulate TMS applied write but HTTP response dropped
                return new TmsClient.TmsWriteResult(false, true, "Simulated dropped response");
            }

            @Override
            public boolean isActionReflected(TmsAction action, String awb, String apiKeyOverride) {
                return true;
            }
        }, timeline);

        TmsAction action = new TmsAction("t1", "s1", "c1", "REATTEMPT", 1,
                Map.of("delivery_date", LocalDate.now().plusDays(1).toString(), "delivery_slot", "MORNING"));

        TmsAction result = service.executeIdempotent(action, "DLV123", null);
        assertEquals(TmsActionState.CONFIRMED, result.getState());
        assertEquals(1, writeCalls.get());
        assertTrue(timeline.getForShipment("t1", "s1").stream()
                .anyMatch(e -> e.eventType().equals("TMS_ACTION_RECONCILED_CONFIRMED")));
    }

    @Test
    void rateLimiterCapsAt30PerMinute() {
        Clock fixed = Clock.fixed(Instant.parse("2026-12-27T12:00:00Z"), ZoneOffset.UTC);
        TmsRateLimiter limiter = new TmsRateLimiter(30, fixed);
        for (int i = 0; i < 30; i++) {
            assertTrue(limiter.tryAcquire(), "Request " + i + " should be allowed");
        }
        assertFalse(limiter.tryAcquire(), "31st request within 60s must be rejected");
    }

    @Test
    void policyRejectsOptedOutAndInvalidPincode() {
        PolicyValidationService policy = new PolicyValidationService();
        var optedOut = policy.validateProposal(OutcomeType.REATTEMPT, Map.of(),
                List.of("REATTEMPT"), true, false);
        assertFalse(optedOut.allowed());

        var badPin = policy.validateProposal(OutcomeType.ADDRESS_CORRECTION,
                Map.of("address_line", "House 12 MG Road", "pincode", "001234"),
                List.of("ADDRESS_CORRECTION"), false, false);
        assertFalse(badPin.allowed());
    }

    @Test
    void reminderRespectsOptOut() {
        ReminderService reminders = new ReminderService();
        reminders.scheduleOnce("t1", "c1", Instant.now().minusSeconds(60));
        assertFalse(reminders.canSendNow("c1", true, false, "21:00", "09:00", "Asia/Kolkata"));
    }

    @Test
    void logRedactorMasksPhoneEmailAndKeys() {
        String raw = "Call 9876543210 or mail test@example.com with api_secret_1234567890";
        String redacted = LogRedactor.redact(raw);
        assertFalse(redacted.contains("9876543210"));
        assertFalse(redacted.contains("test@example.com"));
        assertFalse(redacted.contains("api_secret_1234567890"));
    }
}
