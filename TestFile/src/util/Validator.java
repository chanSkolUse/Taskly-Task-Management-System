package util;

import model.Task;
import ui.AppConstants;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Validator.java
 * ---------------
 * Central validation class.  All user input passes through here before
 * being handed to a Manager.  Returns a ValidationResult containing any
 * error messages and optional warnings so the UI can display them clearly.
 */
public class Validator {

    // ── Result ────────────────────────────────────────────────────────────────

    public static class ValidationResult {
        private final List<String> errors   = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public void addError(String msg)   { errors.add(msg); }
        public void addWarning(String msg) { warnings.add(msg); }

        public boolean isValid()            { return errors.isEmpty(); }
        public List<String> getErrors()     { return errors; }
        public List<String> getWarnings()   { return warnings; }

        /** Human-readable multi-line summary of all errors. */
        public String errorSummary() {
            return String.join("\n", errors);
        }

        /** Human-readable multi-line summary of all warnings. */
        public String warningSummary() {
            return String.join("\n", warnings);
        }
    }

    // ── Task validation ───────────────────────────────────────────────────────

    /**
     * Validate all task fields.
     * @param title       raw title string from the UI
     * @param description raw description string from the UI
     * @param deadlineStr raw deadline string from the UI (may be blank)
     * @return ValidationResult; call isValid() to check pass/fail
     */
    public static ValidationResult validateTask(String title, String description, String deadlineStr) {
        ValidationResult r = new ValidationResult();

        // Title
        if (title == null || title.isBlank()) {
            r.addError(AppConstants.ERR_TITLE_EMPTY);
        } else if (title.length() > 100) {
            r.addError(AppConstants.ERR_TITLE_LONG);
        }

        // Description
        if (description != null && description.length() > 1000) {
            r.addError(AppConstants.ERR_DESC_LONG);
        }

        // Deadline (optional — blank is allowed)
        if (deadlineStr != null && !deadlineStr.isBlank()) {
            try {
                LocalDate dl = LocalDate.parse(deadlineStr.trim(), Task.DATE_FMT);
                if (dl.isBefore(LocalDate.now())) {
                    r.addWarning(AppConstants.ERR_DEADLINE_PAST);
                }
            } catch (DateTimeParseException e) {
                r.addError(AppConstants.ERR_DEADLINE_FMT);
            }
        }

        return r;
    }

    // ── Note validation ───────────────────────────────────────────────────────

    /**
     * Validate note title and content.
     */
    public static ValidationResult validateNote(String title, String content) {
        ValidationResult r = new ValidationResult();

        // Title
        if (title == null || title.isBlank()) {
            r.addError(AppConstants.ERR_TITLE_EMPTY);
        } else if (title.length() > 100) {
            r.addError(AppConstants.ERR_TITLE_LONG);
        }

        // Content
        if (content != null && content.length() > 5000) {
            r.addError(AppConstants.ERR_NOTE_CONTENT_LONG);
        }

        return r;
    }

    // ── Deadline parse helper (used by panels after validation passes) ─────────

    /**
     * Parse a validated deadline string. Returns null for blank input.
     * Call only after validateTask() has confirmed the format is correct.
     */
    public static LocalDate parseDeadline(String deadlineStr) {
        if (deadlineStr == null || deadlineStr.isBlank()) return null;
        try { return LocalDate.parse(deadlineStr.trim(), Task.DATE_FMT); }
        catch (DateTimeParseException e) { return null; }
    }
}
