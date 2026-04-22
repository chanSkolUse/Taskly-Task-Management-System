package ui;

import manager.NoteManager;
import model.Note;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * SearchNotesPanel.java
 * ----------------------
 * Shows "Search Notes" centered placeholder until the user starts typing.
 * Results are clickable cards → navigates to My Notes and highlights the note.
 * reset() clears the field and restores the placeholder when switching panels.
 */
public class SearchNotesPanel extends JPanel {

    private JPanel       centerPanel;
    private JTextField   searchField;
    private CardLayout   centerLayout;

    private MyNotesPanel myNotesPanel;
    private CardLayout   appCardLayout;
    private JPanel       contentPanel;

    private static final String CARD_PLACEHOLDER = "PLACEHOLDER";
    private static final String CARD_RESULTS     = "RESULTS";

    public SearchNotesPanel() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG);
        build();
    }

    public void setNavigationRefs(MyNotesPanel notes, JPanel content, CardLayout layout) {
        this.myNotesPanel  = notes;
        this.contentPanel  = content;
        this.appCardLayout = layout;
    }

    // ── Reset ─────────────────────────────────────────────────────────────────
    public void reset() {
        searchField.setText("");
        centerLayout.show(centerPanel, CARD_PLACEHOLDER);
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void build() {
        add(UIHelper.buildHeader("Search Notes", null), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(AppConstants.BG);
        wrapper.setBorder(new EmptyBorder(12, 12, 12, 12));

        searchField = UIHelper.buildTextField("Search by title or content — press Enter");
        wrapper.add(searchField, BorderLayout.NORTH);

        centerLayout = new CardLayout();
        centerPanel  = new JPanel(centerLayout);
        centerPanel.setBackground(AppConstants.BG);
        centerPanel.add(SearchTaskPanel.buildPlaceholder("Search Notes", "📝"), CARD_PLACEHOLDER);

        JPanel resultsWrapper = new JPanel(new BorderLayout());
        resultsWrapper.setBackground(AppConstants.BG);
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(AppConstants.BG);
        JScrollPane scroll = new JScrollPane(resultsPanel);
        scroll.setBorder(null); scroll.getViewport().setBackground(AppConstants.BG);
        resultsWrapper.add(scroll, BorderLayout.CENTER);
        centerPanel.add(resultsWrapper, CARD_RESULTS);

        wrapper.add(centerPanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (searchField.getText().isBlank()) centerLayout.show(centerPanel, CARD_PLACEHOLDER);
            }
        });
        searchField.addActionListener(e -> runSearch(searchField.getText().trim(), resultsPanel));
    }

    // ── Search ────────────────────────────────────────────────────────────────
    private void runSearch(String query, JPanel resultsPanel) {
        if (query.isBlank()) { centerLayout.show(centerPanel, CARD_PLACEHOLDER); return; }

        resultsPanel.removeAll();
        centerLayout.show(centerPanel, CARD_RESULTS);

        List<Note> results = NoteManager.getInstance().search(query);

        if (results.isEmpty()) {
            JLabel none = new JLabel("  No notes found for \"" + query + "\"");
            none.setForeground(AppConstants.TEXT_MUTED);
            none.setFont(new Font("SansSerif", Font.ITALIC, 13));
            none.setBorder(new EmptyBorder(12, 8, 8, 8));
            resultsPanel.add(none);
        } else {
            JLabel hint = new JLabel("  " + results.size() + " result(s) — click to jump");
            hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
            hint.setForeground(AppConstants.TEXT_MUTED);
            hint.setBorder(new EmptyBorder(2, 4, 6, 4));
            resultsPanel.add(hint);
            for (Note note : results) {
                resultsPanel.add(buildResultCard(note));
                resultsPanel.add(Box.createVerticalStrut(4));
            }
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    // ── Result card ───────────────────────────────────────────────────────────
    private JPanel buildResultCard(Note note) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(8, 12, 8, 12)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Color dot
        JPanel dot = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(note.getColor()); g2.fillOval(0, 8, 16, 16); g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(22, 32)); dot.setOpaque(false);

        JLabel titleLbl = new JLabel(note.getTitle());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(AppConstants.TEXT_DARK);

        String cr = note.getContent().replace("\n", " ").trim();
        JLabel prevLbl = new JLabel(cr.length() > 55 ? cr.substring(0, 55) + "…" : (cr.isEmpty() ? " " : cr));
        prevLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        prevLbl.setForeground(AppConstants.TEXT_MUTED);

        JPanel center = new JPanel(new BorderLayout(0, 2)); center.setBackground(Color.WHITE);
        center.add(titleLbl, BorderLayout.NORTH); center.add(prevLbl, BorderLayout.SOUTH);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); right.setBackground(Color.WHITE);
        JLabel dateLbl = new JLabel(note.getDateModifiedStr().substring(0, 10));
        dateLbl.setFont(new Font("SansSerif", Font.PLAIN, 10)); dateLbl.setForeground(AppConstants.TEXT_MUTED); right.add(dateLbl);
        JLabel arrow = new JLabel("→"); arrow.setFont(new Font("SansSerif", Font.BOLD, 14)); arrow.setForeground(AppConstants.ACCENT); right.add(arrow);

        card.add(dot, BorderLayout.WEST); card.add(center, BorderLayout.CENTER); card.add(right, BorderLayout.EAST);

        Color hover = new Color(0xF0F7FF);
        MouseAdapter ma = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigate(note); }
            public void mouseEntered(MouseEvent e) { card.setBackground(hover); center.setBackground(hover); right.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { card.setBackground(Color.WHITE); center.setBackground(Color.WHITE); right.setBackground(Color.WHITE); }
        };
        card.addMouseListener(ma); center.addMouseListener(ma); right.addMouseListener(ma);
        titleLbl.addMouseListener(ma); prevLbl.addMouseListener(ma);
        return card;
    }

    private void navigate(Note note) {
        if (myNotesPanel == null) return;
        myNotesPanel.highlightNote(note.getNoteID());
        appCardLayout.show(contentPanel, "NOTES");
    }
}
