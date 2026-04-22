package ui;

import manager.TaskManager;
import model.Task;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * SearchTaskPanel.java
 * ---------------------
 * Shows "Search Tasks" centered placeholder until the user starts typing.
 * Results are clickable cards → navigates to Inbox and highlights the task.
 * reset() clears the field and restores the placeholder when switching panels.
 */
public class SearchTaskPanel extends JPanel {

    private JPanel       centerPanel;   // swaps between placeholder and results
    private JTextField   searchField;
    private CardLayout   centerLayout;

    private InboxPanel   inboxPanel;
    private CardLayout   appCardLayout;
    private JPanel       contentPanel;

    private static final String CARD_PLACEHOLDER = "PLACEHOLDER";
    private static final String CARD_RESULTS     = "RESULTS";

    public SearchTaskPanel() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG);
        build();
    }

    public void setNavigationRefs(InboxPanel inbox, JPanel content, CardLayout layout) {
        this.inboxPanel    = inbox;
        this.contentPanel  = content;
        this.appCardLayout = layout;
    }

    // ── Reset: clear field + restore placeholder ──────────────────────────────
    public void reset() {
        searchField.setText("");
        centerLayout.show(centerPanel, CARD_PLACEHOLDER);
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void build() {
        add(UIHelper.buildHeader("Search Task", null), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(AppConstants.BG);
        wrapper.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Search field
        searchField = UIHelper.buildTextField("Search by title or description — press Enter");
        wrapper.add(searchField, BorderLayout.NORTH);

        // Center: placeholder or results
        centerLayout = new CardLayout();
        centerPanel  = new JPanel(centerLayout);
        centerPanel.setBackground(AppConstants.BG);
        centerPanel.add(buildPlaceholder("Search Tasks", "🔍"), CARD_PLACEHOLDER);

        JPanel resultsWrapper = new JPanel(new BorderLayout());
        resultsWrapper.setBackground(AppConstants.BG);
        JPanel resultsPanel = new JPanel();
        resultsPanel.setName("RESULTS_PANEL");
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(AppConstants.BG);
        JScrollPane scroll = new JScrollPane(resultsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AppConstants.BG);
        resultsWrapper.add(scroll, BorderLayout.CENTER);
        centerPanel.add(resultsWrapper, CARD_RESULTS);

        wrapper.add(centerPanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        // Typing shows results card; clearing restores placeholder
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (searchField.getText().isBlank()) {
                    centerLayout.show(centerPanel, CARD_PLACEHOLDER);
                }
            }
        });
        searchField.addActionListener(e -> runSearch(searchField.getText().trim(), resultsPanel));
    }

    // ── Placeholder ───────────────────────────────────────────────────────────
    static JPanel buildPlaceholder(String text, String icon) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppConstants.BG);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0;

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 48));
        p.add(iconLbl, gc); gc.gridy++;

        JLabel textLbl = new JLabel(text);
        textLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        textLbl.setForeground(new Color(0xBBBBBB));
        p.add(textLbl, gc); gc.gridy++;

        JLabel hint = new JLabel("Type above and press Enter to search");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(new Color(0xCCCCCC));
        p.add(hint, gc);

        return p;
    }

    // ── Search ────────────────────────────────────────────────────────────────
    private void runSearch(String query, JPanel resultsPanel) {
        if (query.isBlank()) { centerLayout.show(centerPanel, CARD_PLACEHOLDER); return; }

        resultsPanel.removeAll();
        centerLayout.show(centerPanel, CARD_RESULTS);

        List<Task> results = TaskManager.getInstance().search(query);

        if (results.isEmpty()) {
            JLabel none = new JLabel("  No tasks found for \"" + query + "\"");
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
            for (Task task : results) {
                resultsPanel.add(buildResultCard(task));
                resultsPanel.add(Box.createVerticalStrut(4));
            }
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    // ── Result card ───────────────────────────────────────────────────────────
    private JPanel buildResultCard(Task task) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(8, 12, 8, 12)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLbl = new JLabel(task.getTitle());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(task.isCompleted() ? AppConstants.TEXT_MUTED : AppConstants.TEXT_DARK);

        String dp = task.getDescription().replace("\n", " ").trim();
        JLabel descLbl  = new JLabel(dp.length() > 55 ? dp.substring(0, 55) + "…" : (dp.isEmpty() ? " " : dp));
        descLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLbl.setForeground(AppConstants.TEXT_MUTED);

        JPanel left = new JPanel(new BorderLayout(0, 2)); left.setBackground(Color.WHITE);
        left.add(titleLbl, BorderLayout.NORTH); left.add(descLbl, BorderLayout.SOUTH);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); right.setBackground(Color.WHITE);
        right.add(UIHelper.buildStatusBadge(task.getStatus()));
        JLabel dl = new JLabel(task.getDeadlineStr()); dl.setFont(new Font("SansSerif", Font.PLAIN, 11)); dl.setForeground(AppConstants.TEXT_MUTED); right.add(dl);
        JLabel arrow = new JLabel("→"); arrow.setFont(new Font("SansSerif", Font.BOLD, 14)); arrow.setForeground(AppConstants.ACCENT); right.add(arrow);

        card.add(left, BorderLayout.CENTER); card.add(right, BorderLayout.EAST);

        Color hover = new Color(0xF0F7FF);
        MouseAdapter ma = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigate(task); }
            public void mouseEntered(MouseEvent e) { card.setBackground(hover); left.setBackground(hover); right.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { card.setBackground(Color.WHITE); left.setBackground(Color.WHITE); right.setBackground(Color.WHITE); }
        };
        card.addMouseListener(ma); left.addMouseListener(ma); right.addMouseListener(ma);
        titleLbl.addMouseListener(ma); descLbl.addMouseListener(ma);
        return card;
    }

    private void navigate(Task task) {
        if (inboxPanel == null) return;
        inboxPanel.highlightTask(task.getTaskID());
        appCardLayout.show(contentPanel, "INBOX");
    }
}
