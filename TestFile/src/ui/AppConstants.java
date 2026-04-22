package ui;

import java.awt.Color;

/**
 * AppConstants.java — Shared UI palette, note colors, and validation messages.
 */
public class AppConstants {

    // ── Core palette ──────────────────────────────────────────────────────────
    public static final Color BG           = new Color(0xF5F5F5);
    public static final Color SIDEBAR_BG   = new Color(0xE8E8E8);
    public static final Color HEADER_BG    = new Color(0xD0D0D0);
    public static final Color ACCENT       = new Color(0x4A90D9);
    public static final Color TASK_BG      = Color.WHITE;
    public static final Color BORDER_CLR   = new Color(0xC0C0C0);
    public static final Color TEXT_DARK    = new Color(0x222222);
    public static final Color TEXT_MUTED   = new Color(0x888888);
    public static final Color DANGER       = new Color(0xD9534F);
    public static final Color SUCCESS      = new Color(0x5AA05A);
    public static final Color WARNING      = new Color(0xE8A020);
    public static final Color DETAIL_BG    = new Color(0xF0F4F8);  // right task-detail sidebar

    // Status badge colours
    public static final Color STATUS_PENDING   = new Color(0x4A90D9);
    public static final Color STATUS_COMPLETED = new Color(0x5AA05A);
    public static final Color STATUS_OVERDUE   = new Color(0xD9534F);

    // Highlight (search navigation)
    public static final Color HIGHLIGHT_BG     = new Color(0xFFF3CD);
    public static final Color HIGHLIGHT_BORDER = new Color(0xFFC107);

    // ── Extended note colour palette (20 colours) ─────────────────────────────
    public static final Color[] NOTE_PALETTE = {
        // Warm
        new Color(0xC8A0A0),  // Rose
        new Color(0xF4A0A0),  // Coral
        new Color(0xF4C07A),  // Peach
        new Color(0xF0D080),  // Amber
        new Color(0xF5E6A3),  // Lemon
        // Cool greens
        new Color(0xA0C8A0),  // Sage
        new Color(0x90D4A0),  // Mint
        new Color(0xA8D8B0),  // Seafoam
        // Blues
        new Color(0xA0A0C8),  // Periwinkle
        new Color(0x90B8E0),  // Sky
        new Color(0xA8C4E8),  // Cornflower
        new Color(0xB0D0F0),  // Ice Blue
        // Purples / Mauves
        new Color(0xC4A0C8),  // Lavender
        new Color(0xD4A8D8),  // Lilac
        new Color(0xE0B8E0),  // Thistle
        // Neutrals
        new Color(0xB0B0B0),  // Grey
        new Color(0xC8C0B0),  // Warm Grey
        new Color(0xD8D0C0),  // Sand
        new Color(0xC0D0C0),  // Mist
        new Color(0xD0C8C0),  // Oat
    };

    public static final String[] NOTE_PALETTE_NAMES = {
        "Rose",      "Coral",      "Peach",   "Amber",  "Lemon",
        "Sage",      "Mint",       "Seafoam",
        "Periwinkle","Sky",        "Cornflower","Ice Blue",
        "Lavender",  "Lilac",      "Thistle",
        "Grey",      "Warm Grey",  "Sand",    "Mist",   "Oat",
    };

    // ── Validation messages ───────────────────────────────────────────────────
    public static final String ERR_TITLE_EMPTY    = "Title cannot be empty.";
    public static final String ERR_TITLE_LONG     = "Title must be 100 characters or fewer.";
    public static final String ERR_DEADLINE_FMT   = "Deadline must be in M/d/yyyy format (e.g. 4/14/2026).";
    public static final String ERR_DEADLINE_PAST  = "Warning: the deadline you entered is in the past.";
    public static final String ERR_DESC_LONG      = "Description must be 1000 characters or fewer.";
    public static final String ERR_NOTE_CONTENT_LONG = "Note content must be 5000 characters or fewer.";
}
