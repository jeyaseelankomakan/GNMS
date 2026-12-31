package gnms;

import java.time.LocalDate;
import java.util.Map;

/** All input rules. Every method returns an error message, or null when the value is fine. */
final class Validator {

    private Validator() {
    }

    // ── Single values (never called with an empty value) ──────────────────────

    /** Letters of any language, so Tamil and Sinhala names work. */
    static String name(String value) {
        return value.matches("(?=.*\\p{L})[\\p{L}\\p{M}\\u200C\\u200D .'\\-]+")
                ? null : "can contain only letters, spaces, dots, hyphens and apostrophes.";
    }

    static String text(String value) {
        return value.matches(".*[\\p{L}\\p{N}].*") ? null : "must contain letters or numbers.";
    }

    static String code(String value) {
        return value.matches("[A-Za-z0-9][A-Za-z0-9/\\-]*")
                ? null : "can contain only letters, numbers, '-' and '/'.";
    }

    static String nic(String value) {
        return value.matches("\\d{9}[VvXx]|\\d{12}")
                ? null : "must be 9 digits followed by V or X, or 12 digits.";
    }

    static String phone(String value) {
        return value.matches("\\d{10}") ? null : "must be exactly 10 digits.";
    }

    static String email(String value) {
        return value.matches("[A-Za-z0-9+_.\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")
                ? null : "must be a valid address (e.g. user@example.com).";
    }

    static String username(String value) {
        return value.matches("(?=.*[A-Za-z])[A-Za-z0-9._\\-]+")
                ? null : "must contain a letter and may use letters, numbers, '.', '_' and '-'.";
    }

    static String password(String value) {
        return value.length() >= Passwords.MIN_LENGTH
                ? null : "must have at least " + Passwords.MIN_LENGTH + " characters.";
    }

    // ── Dates ────────────────────────────────────────────────────────────────

    static String notFuture(LocalDate date) {
        return date.isAfter(LocalDate.now()) ? "cannot be in the future." : null;
    }

    // ── Rules that need several fields. Keys are database column names. ───────

    static String certificate(Map<String, Object> row, boolean adding) {
        LocalDate issued = (LocalDate) row.get("issue_date");
        LocalDate validUntil = (LocalDate) row.get("validity_period");
        if (adding && !issued.equals(LocalDate.now())) {
            return "Issue Date must be today for a new certificate.";
        }
        if (validUntil != null && !validUntil.isAfter(issued)) {
            return "Validity Period must be after the Issue Date.";
        }
        return null;
    }

    static String welfare(Map<String, Object> row, boolean adding) {
        LocalDate date = (LocalDate) row.get("distribution_date");
        Object status = row.get("status");
        boolean stillToCome = "pending".equals(status) || "approved".equals(status);
        return adding && stillToCome && date.isBefore(LocalDate.now())
                ? "Distribution Date cannot be before today for a pending or approved service." : null;
    }

    static String community(Map<String, Object> row, boolean adding) {
        LocalDate date = (LocalDate) row.get("activity_date");
        LocalDate today = LocalDate.now();
        Object status = row.get("status");
        if (adding && "planned".equals(status) && date.isBefore(today)) {
            return "Activity Date cannot be in the past for a planned activity.";
        }
        if (("ongoing".equals(status) || "completed".equals(status)) && date.isAfter(today)) {
            return "Activity Date cannot be in the future for an ongoing or completed activity.";
        }
        return null;
    }

    static String incident(Map<String, Object> row, boolean adding) {
        return row.get("complainant_id").equals(row.get("accused_id"))
                ? "Complainant ID and Accused ID cannot be the same." : null;
    }
}
