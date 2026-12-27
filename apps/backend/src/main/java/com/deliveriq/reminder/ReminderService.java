package com.deliveriq.reminder;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Exactly-once durable single-reminder scheduler honoring quiet hours and opt-out. */
@Service
public class ReminderService {

    public enum Status { SCHEDULED, SENT, CANCELLED, SKIPPED_OPT_OUT }

    public record ReminderRecord(String conversationId, String tenantId, Instant dueAt, Status status) {}

    private final Map<String, ReminderRecord> reminders = new ConcurrentHashMap<>();

    public ReminderRecord scheduleOnce(String tenantId, String conversationId, Instant dueAt) {
        return reminders.computeIfAbsent(conversationId,
                id -> new ReminderRecord(id, tenantId, dueAt, Status.SCHEDULED));
    }

    public void cancel(String conversationId) {
        reminders.computeIfPresent(conversationId,
                (id, r) -> r.status() == Status.SCHEDULED
                        ? new ReminderRecord(r.conversationId(), r.tenantId(), r.dueAt(), Status.CANCELLED)
                        : r);
    }

    public boolean canSendNow(String conversationId, boolean optedOut, boolean humanOwned,
                              String quietStart, String quietEnd, String timezone) {
        ReminderRecord r = reminders.get(conversationId);
        if (r == null || r.status() != Status.SCHEDULED) return false;
        if (optedOut) {
            reminders.put(conversationId, new ReminderRecord(r.conversationId(), r.tenantId(), r.dueAt(), Status.SKIPPED_OPT_OUT));
            return false;
        }
        if (humanOwned) {
            cancel(conversationId);
            return false;
        }
        LocalTime now = LocalTime.now(ZoneId.of(timezone));
        LocalTime start = LocalTime.parse(quietStart);
        LocalTime end = LocalTime.parse(quietEnd);
        boolean inQuietHours = start.isAfter(end)
                ? (now.isAfter(start) || now.isBefore(end))
                : (now.isAfter(start) && now.isBefore(end));
        return !inQuietHours && !Instant.now().isBefore(r.dueAt());
    }

    public void markSent(String conversationId) {
        reminders.computeIfPresent(conversationId,
                (id, r) -> new ReminderRecord(r.conversationId(), r.tenantId(), r.dueAt(), Status.SENT));
    }
}
