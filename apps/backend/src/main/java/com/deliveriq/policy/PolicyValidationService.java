package com.deliveriq.policy;

import com.deliveriq.outcome.OutcomeType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Deterministic policy validation executed before any external TMS write. */
@Service
public class PolicyValidationService {
    private static final Pattern VALID_PINCODE = Pattern.compile("^[1-9]\\d{5}$");
    private static final Set<String> VALID_SLOTS = Set.of("MORNING", "AFTERNOON", "EVENING");

    public record ValidationResult(boolean allowed, String reason) {}

    public ValidationResult validateProposal(
            OutcomeType outcomeType,
            Map<String, Object> payload,
            List<String> allowedActions,
            boolean optedOut,
            boolean humanOwned
    ) {
        if (optedOut) {
            return new ValidationResult(false, "Customer opted out");
        }
        if (humanOwned) {
            return new ValidationResult(false, "Conversation owned by human operator");
        }
        if (!allowedActions.contains(outcomeType.name())) {
            return new ValidationResult(false, "Action not permitted by tenant brand config: " + outcomeType);
        }
        return switch (outcomeType) {
            case REATTEMPT -> validateReattempt(payload);
            case ADDRESS_CORRECTION -> validateAddress(payload);
            case PREPAID_REQUEST, RTO_REQUEST -> new ValidationResult(true, null);
            default -> new ValidationResult(false, "Non-executable outcome type");
        };
    }

    private ValidationResult validateReattempt(Map<String, Object> payload) {
        Object dateObj = payload.get("delivery_date");
        Object slotObj = payload.get("delivery_slot");
        if (dateObj == null || slotObj == null) {
            return new ValidationResult(false, "Missing delivery_date or delivery_slot");
        }
        try {
            LocalDate date = LocalDate.parse(String.valueOf(dateObj));
            if (date.isBefore(LocalDate.now())) {
                return new ValidationResult(false, "Delivery date cannot be in the past");
            }
        } catch (Exception e) {
            return new ValidationResult(false, "Invalid delivery_date format");
        }
        if (!VALID_SLOTS.contains(String.valueOf(slotObj).toUpperCase())) {
            return new ValidationResult(false, "Invalid delivery_slot");
        }
        return new ValidationResult(true, null);
    }

    private ValidationResult validateAddress(Map<String, Object> payload) {
        Object line = payload.get("address_line");
        Object pin = payload.get("pincode");
        if (line == null || String.valueOf(line).trim().length() < 10) {
            return new ValidationResult(false, "Address line too short");
        }
        if (pin == null || !VALID_PINCODE.matcher(String.valueOf(pin).trim()).matches()) {
            return new ValidationResult(false, "Invalid 6-digit Indian pincode");
        }
        return new ValidationResult(true, null);
    }
}
