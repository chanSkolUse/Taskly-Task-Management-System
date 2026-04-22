package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * TaskManagerApp.java  ("Taskly")
 * ---------------------------------
 * Main JFrame.
 *
 * New in this version:
 *   - TaskDetailSidebar: right-side sliding panel for task details/editing
 *   - Nav buttons call reset() on search panels when switching away from them
 *     (clears text field + restores placeholder)
 *   - All InboxPanel instances share the same TaskDetailSidebar
 */
public class TaskManagerApp extends JFrame {

    private InboxPanel        inboxPanel;
    private InboxPanel        todayPanel;
    private MyNotesPanel      myNotesPanel;
    private SearchTaskPanel   searchTaskPanel;
    private SearchNotesPanel  searchNotesPanel;
    private TaskDetailSidebar detailSidebar;

    private CardLayout cardLayout;
    private JPanel     contentPanel;
    private JPanel     mainArea;      // CENTER: content + right sidebar
    private JButton    activeNavBtn;

    // Track which card is currently showing so we can call reset() on leaving
    private String currentCard = "INBOX";

    public TaskManagerApp() {
        setTitle("Taskly");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 650);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppConstants.BG);

        // Build content first
        buildContent();

        // Right sidebar
        detailSidebar = new TaskDetailSidebar(() -> {
            inboxPanel.refreshList();
            todayPanel.refreshList();
        });

        // Wire sidebar into inbox panels
        inboxPanel.setDetailSidebar(detailSidebar);
        todayPanel.setDetailSidebar(detailSidebar);

        // Wire search navigation refs
        searchTaskPanel.setNavigationRefs(inboxPanel, contentPanel, cardLayout);
        searchNotesPanel.setNavigationRefs(myNotesPanel, contentPanel, cardLayout);

        // Main area = content + right sidebar
        mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(AppConstants.BG);
        mainArea.add(contentPanel,  BorderLayout.CENTER);
        mainArea.add(detailSidebar, BorderLayout.EAST);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(mainArea,       BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);
    }

    // ── App icon ──────────────────────────────────────────────────────────────
    private Image createAppIcon() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(AppConstants.ACCENT); g2.fillRoundRect(0, 0, 32, 32, 8, 8);
        g2.setColor(Color.WHITE); g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("T", (32 - fm.stringWidth("T")) / 2, 24);
        g2.dispose(); return img;
    }

    // ── Content ───────────────────────────────────────────────────────────────
    private void buildContent() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppConstants.BG);

        inboxPanel       = new InboxPanel("Inbox", false);
        todayPanel       = new InboxPanel("Today", true);
        myNotesPanel     = new MyNotesPanel(contentPanel, cardLayout);
        searchTaskPanel  = new SearchTaskPanel();
        searchNotesPanel = new SearchNotesPanel();

        contentPanel.add(inboxPanel,        "INBOX");
        contentPanel.add(todayPanel,         "TODAY");
        contentPanel.add(searchTaskPanel,    "SEARCH_TASK");
        contentPanel.add(myNotesPanel,       "NOTES");
        contentPanel.add(searchNotesPanel,   "SEARCH_NOTES");

        cardLayout.show(contentPanel, "INBOX");
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppConstants.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(170, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppConstants.BORDER_CLR));

        sidebar.add(Box.createVerticalStrut(14));

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setBackground(AppConstants.SIDEBAR_BG);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel logo = new JLabel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppConstants.ACCENT); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
                g2.setColor(Color.WHITE); g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("T", (getWidth()-fm.stringWidth("T"))/2, getHeight()-4);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(24, 24)); logo.setOpaque(false);

        JLabel appName = new JLabel("Taskly");
        appName.setFont(new Font("SansSerif", Font.BOLD, 16));
        appName.setForeground(AppConstants.TEXT_DARK);

        brand.add(logo); brand.add(appName);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(14));

        sidebar.add(sectionLabel("TASKS"));
        String[] taskLabels = {"Inbox", "Today", "Search Task"};
        String[] taskCards  = {"INBOX", "TODAY", "SEARCH_TASK"};
        JButton firstBtn = null;
        for (int i = 0; i < taskLabels.length; i++) {
            JButton btn = navButton(taskLabels[i], taskCards[i]);
            sidebar.add(btn);
            if (firstBtn == null) { firstBtn = btn; activateNav(btn); activeNavBtn = btn; }
        }

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(sectionLabel("NOTES"));
        String[] noteLabels = {"My Notes", "Search Notes"};
        String[] noteCards  = {"NOTES",    "SEARCH_NOTES"};
        for (int i = 0; i < noteLabels.length; i++) sidebar.add(navButton(noteLabels[i], noteCards[i]));

        sidebar.add(Box.createVerticalGlue());

        JLabel version = new JLabel("  Taskly v1.0");
        version.setFont(new Font("SansSerif", Font.PLAIN, 10));
        version.setForeground(AppConstants.TEXT_MUTED);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(version);
        sidebar.add(Box.createVerticalStrut(8));

        return sidebar;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(AppConstants.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(4, 16, 2, 0));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return l;
    }

    private JButton navButton(String label, String cardKey) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(8, 16, 8, 8));
        btn.setBackground(AppConstants.SIDEBAR_BG);
        btn.setForeground(AppConstants.TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setOpaque(true); btn.setBorderPainted(false);

        btn.addActionListener(e -> {
            if (activeNavBtn != null) deactivateNav(activeNavBtn);
            activateNav(btn); activeNavBtn = btn;

            // ── Reset the panel we are leaving ────────────────────────────────
            resetCurrentPanel(currentCard);

            // ── Refresh task lists on every visit ─────────────────────────────
            if (cardKey.equals("INBOX")) { inboxPanel.reset(); detailSidebar.hide(); }
            if (cardKey.equals("TODAY")) { todayPanel.reset(); detailSidebar.hide(); }
            if (cardKey.equals("NOTES")) myNotesPanel.reset();

            currentCard = cardKey;
            cardLayout.show(contentPanel, cardKey);
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != activeNavBtn) btn.setBackground(new Color(0xDDDDDD));
            }
            public void mouseExited(MouseEvent e) {
                if (btn != activeNavBtn) btn.setBackground(AppConstants.SIDEBAR_BG);
            }
        });

        return btn;
    }

    /** Reset the panel we are navigating AWAY from (clears search fields). */
    private void resetCurrentPanel(String card) {
        switch (card) {
            case "SEARCH_TASK":  searchTaskPanel.reset();  break;
            case "SEARCH_NOTES": searchNotesPanel.reset(); break;
        }
    }

    private void activateNav(JButton btn) {
        btn.setBackground(AppConstants.ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD));
    }

    private void deactivateNav(JButton btn) {
        btn.setBackground(AppConstants.SIDEBAR_BG);
        btn.setForeground(AppConstants.TEXT_DARK);
        btn.setFont(btn.getFont().deriveFont(Font.PLAIN));
    }

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(TaskManagerApp::new);
    }
}
