package ui;

import manager.NoteManager;
import model.Note;
import util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MyNotesPanel.java
 * ------------------
 * Left-aligned note cards. Creating a note opens the editor immediately.
 * Full 20-colour palette in the add-note dialog.
 * Validator used for title/content inputs.
 */
public class MyNotesPanel extends JPanel {

    private final JPanel     contentPanel;
    private final CardLayout cardLayout;
    private       JPanel     noteListPanel;
    private String           highlightNoteId = null;

    public MyNotesPanel(JPanel contentPanel, CardLayout cardLayout) {
        this.contentPanel = contentPanel;
        this.cardLayout   = cardLayout;
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG);
        build();
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void build() {
        add(UIHelper.buildHeader("My Notes", this::showAddNoteDialog), BorderLayout.NORTH);

        noteListPanel = new JPanel();
        noteListPanel.setLayout(new BoxLayout(noteListPanel, BoxLayout.Y_AXIS));
        noteListPanel.setBackground(AppConstants.BG);
        noteListPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(noteListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AppConstants.BG);
        add(scroll, BorderLayout.CENTER);

        refreshGrid();
    }

    // ── Reset (called by nav on panel switch) ─────────────────────────────────
    public void reset() {
        highlightNoteId = null;
        refreshGrid();
    }

    // ── Highlight API ─────────────────────────────────────────────────────────
    public void highlightNote(String noteId) {
        this.highlightNoteId = noteId;
        refreshGrid();
        Timer t = new Timer(100, e -> scrollToHighlight());
        t.setRepeats(false); t.start();
    }

    private void scrollToHighlight() {
        for (Component c : noteListPanel.getComponents()) {
            if (c instanceof JPanel && AppConstants.HIGHLIGHT_BG.equals(c.getBackground())) {
                noteListPanel.scrollRectToVisible(c.getBounds()); break;
            }
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────
    public void refreshGrid() {
        noteListPanel.removeAll();
        List<Note> notes = NoteManager.getInstance().getAllNotes();

        if (notes.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setBackground(AppConstants.BG);
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.gridy = 0;
            JLabel icon = new JLabel("📝"); icon.setFont(new Font("SansSerif", Font.PLAIN, 40)); empty.add(icon, gc); gc.gridy++;
            JLabel lbl  = new JLabel("No notes yet. Press + to create one.");
            lbl.setFont(new Font("SansSerif", Font.ITALIC, 14)); lbl.setForeground(AppConstants.TEXT_MUTED); empty.add(lbl, gc);
            noteListPanel.add(empty);
        } else {
            for (Note note : notes) {
                boolean hl = highlightNoteId != null && note.getNoteID().equals(highlightNoteId);
                noteListPanel.add(buildNoteCard(note, hl));
                noteListPanel.add(Box.createVerticalStrut(8));
            }
        }

        noteListPanel.revalidate();
        noteListPanel.repaint();
    }

    // ── Note card (wireframe: title bar + content lines + date) ───────────────
    private JPanel buildNoteCard(Note note, boolean highlight) {
        JPanel card = new JPanel(new BorderLayout());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        card.setBackground(highlight ? AppConstants.HIGHLIGHT_BG : note.getColor());
        card.setBorder(highlight
            ? BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.HIGHLIGHT_BORDER, 2),
                new EmptyBorder(0, 0, 0, 0))
            : BorderFactory.createLineBorder(note.getColor().darker(), 1));

        // Title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(0x444444));
        titleBar.setBorder(new EmptyBorder(6, 10, 6, 10));
        JLabel titleLbl = new JLabel(note.getTitle());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLbl.setForeground(Color.WHITE);
        titleBar.add(titleLbl, BorderLayout.WEST);
        card.add(titleBar, BorderLayout.NORTH);

        // Content lines
        JPanel contentBlock = new JPanel();
        contentBlock.setLayout(new BoxLayout(contentBlock, BoxLayout.Y_AXIS));
        contentBlock.setBackground(card.getBackground());
        contentBlock.setBorder(new EmptyBorder(8, 10, 4, 10));
        String[] lines = note.getContent().split("\n");
        int max = Math.min(lines.length, 5);
        for (int i = 0; i < max; i++) {
            String text = lines[i].length() > 45 ? lines[i].substring(0, 45) + "…" : lines[i];
            JLabel l = new JLabel(text.isEmpty() ? " " : text);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(AppConstants.TEXT_DARK);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentBlock.add(l);
        }
        card.add(contentBlock, BorderLayout.CENTER);

        // Date
        JLabel dateLbl = new JLabel(note.getDateModifiedStr().substring(0, 10));
        dateLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        dateLbl.setForeground(AppConstants.TEXT_MUTED);
        dateLbl.setBorder(new EmptyBorder(4, 10, 8, 10));
        card.add(dateLbl, BorderLayout.SOUTH);

        // Interactions
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) showContextMenu(e, note);
                else { highlightNoteId = null; openEditor(note); }
            }
        };
        card.addMouseListener(ma);
        titleBar.addMouseListener(ma);
        contentBlock.addMouseListener(ma);
        for (Component c : contentBlock.getComponents()) c.addMouseListener(ma);

        return card;
    }

    // ── Context menu ──────────────────────────────────────────────────────────
    private void showContextMenu(MouseEvent e, Note note) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem edit   = new JMenuItem("Edit"); edit.addActionListener(ae -> openEditor(note));
        JMenuItem delete = new JMenuItem("Delete"); delete.setForeground(AppConstants.DANGER);
        delete.addActionListener(ae -> {
            int ok = JOptionPane.showConfirmDialog(this, "Delete note \"" + note.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) { NoteManager.getInstance().deleteNote(note); refreshGrid(); }
        });
        menu.add(edit); menu.addSeparator(); menu.add(delete);
        menu.show(e.getComponent(), e.getX(), e.getY());
    }

    // ── Open editor ───────────────────────────────────────────────────────────
    public void openEditor(Note note) {
        String cardKey = "NOTE_EDITOR_" + System.identityHashCode(note);
        NoteEditorPanel editor = new NoteEditorPanel(
            note,
            () -> { refreshGrid(); removeLastCard(); cardLayout.show(contentPanel, "NOTES"); },
            () -> { NoteManager.getInstance().deleteNote(note); refreshGrid(); removeLastCard(); cardLayout.show(contentPanel, "NOTES"); }
        );
        contentPanel.add(editor, cardKey);
        cardLayout.show(contentPanel, cardKey);
    }

    private void removeLastCard() {
        contentPanel.remove(contentPanel.getComponentCount() - 1);
    }

    // ── Add Note dialog with full palette ─────────────────────────────────────
    private void showAddNoteDialog() {
        JTextField titleField  = UIHelper.buildTextField("Note title");
        JTextArea  contentArea = UIHelper.buildTextArea();
        final Color[] chosen   = {AppConstants.NOTE_PALETTE[0]};

        // ── Colour picker: 4-column grid of chips ─────────────────────────────
        int cols = 4;
        JPanel colorGrid = new JPanel(new GridLayout(0, cols, 4, 4));
        colorGrid.setBackground(AppConstants.BG);
        colorGrid.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR),
            new EmptyBorder(6, 6, 6, 6)
        ));

        ButtonGroup bg = new ButtonGroup();
        for (int i = 0; i < AppConstants.NOTE_PALETTE.length; i++) {
            final Color c    = AppConstants.NOTE_PALETTE[i];
            final String nm  = AppConstants.NOTE_PALETTE_NAMES[i];
            JToggleButton chip = buildColorChip(c, nm);
            if (i == 0) chip.setSelected(true);
            chip.addActionListener(e -> chosen[0] = c);
            bg.add(chip);
            colorGrid.add(chip);
        }

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(6, 6, 6, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;
        gc.gridx  = 0; gc.gridy = 0; gc.weightx = 0;

        String[]     lbls   = {"Title *", "Content", "Colour"};
        JComponent[] fields = {titleField, UIHelper.inScroll(contentArea), colorGrid};

        for (int i = 0; i < lbls.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0;
            JLabel l = new JLabel(lbls[i]); l.setFont(new Font("SansSerif", Font.BOLD, 12)); form.add(l, gc);
            gc.gridx = 1; gc.weightx = 1;
            int h = fields[i] instanceof JScrollPane ? 80 : (fields[i] == colorGrid ? 130 : 28);
            fields[i].setPreferredSize(new Dimension(300, h));
            form.add(fields[i], gc);
        }

        // Validation loop
        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Note",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String title   = titleField.getText().trim();
            String content = contentArea.getText().trim();
            Validator.ValidationResult vr = Validator.validateNote(title, content);
            if (!vr.isValid()) {
                JOptionPane.showMessageDialog(this, vr.errorSummary(), "Validation Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            // Create note, open editor immediately
            Note newNote = NoteManager.getInstance().addNote(title, content, chosen[0]);
            refreshGrid();
            openEditor(newNote);   // ← navigate to editor immediately
            break;
        }
    }

    // ── Colour chip factory ───────────────────────────────────────────────────
    private JToggleButton buildColorChip(Color c, String name) {
        JToggleButton btn = new JToggleButton() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? c.darker() : c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (isSelected()) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 6, 6);
                }
                g2.setColor(AppConstants.TEXT_DARK);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(name, (getWidth()-fm.stringWidth(name))/2,
                    getHeight()/2 + fm.getAscent()/2 - 1);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(68, 28));
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(name);
        return btn;
    }
}
