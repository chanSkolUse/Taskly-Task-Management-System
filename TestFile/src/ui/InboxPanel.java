package ui;

import manager.TaskManager;
import model.Task;
import util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

/**
 * InboxPanel.java
 * ----------------
 * Task list for Inbox (all tasks) or Today (tasks due today).
 *
 * New in this version:
 *   - "No tasks for today" empty-state when todayOnly and list is empty
 *   - Search field reset when panel is shown via resetSearchField()
 *   - Task row click opens TaskDetailSidebar on the right
 *   - Full Validator-based error handling on add/edit dialogs
 *   - Removed bottom ADD TASK button (header + only)
 */
public class InboxPanel extends JPanel {

    private final String  panelTitle;
    private final boolean todayOnly;
    private       JPanel  listPanel;
    private       JScrollPane scrollPane;

    private String              highlightTaskId = null;
    private TaskDetailSidebar   detailSidebar;  // injected by TaskManagerApp

    public InboxPanel(String panelTitle, boolean todayOnly) {
        this.panelTitle = panelTitle;
        this.todayOnly  = todayOnly;
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG);
        build();
    }

    // ── Sidebar injection ─────────────────────────────────────────────────────
    public void setDetailSidebar(TaskDetailSidebar sidebar) {
        this.detailSidebar = sidebar;
    }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void build() {
        add(UIHelper.buildHeader(panelTitle, this::showAddTaskDialog), BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(AppConstants.BG);
        listPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppConstants.BG);
        add(scrollPane, BorderLayout.CENTER);

        refreshList();
    }

    // ── Reset (called by nav button on panel switch) ──────────────────────────
    /** Clears the highlight so re-navigating here shows a clean list. */
    public void reset() {
        highlightTaskId = null;
        refreshList();
    }

    // ── Highlight API ─────────────────────────────────────────────────────────
    public void highlightTask(String taskId) {
        this.highlightTaskId = taskId;
        refreshList();
        Timer t = new Timer(100, e -> scrollToHighlight());
        t.setRepeats(false);
        t.start();
    }

    private void scrollToHighlight() {
        for (Component c : listPanel.getComponents()) {
            if (c instanceof JPanel && AppConstants.HIGHLIGHT_BG.equals(c.getBackground())) {
                listPanel.scrollRectToVisible(c.getBounds());
                break;
            }
        }
    }

    // ── Refresh ───────────────────────────────────────────────────────────────
    public void refreshList() {
        listPanel.removeAll();

        List<Task> source = todayOnly
            ? TaskManager.getInstance().getTasksDueToday()
            : TaskManager.getInstance().getAllTasks();

        if (source.isEmpty()) {
            // ── Empty state ──────────────────────────────────────────────────
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setBackground(AppConstants.BG);
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.gridy = 0;

            JLabel icon = new JLabel(todayOnly ? "📅" : "✅");
            icon.setFont(new Font("SansSerif", Font.PLAIN, 40));
            empty.add(icon, gc); gc.gridy++;

            String msg = todayOnly ? "No tasks for today!" : "No tasks yet. Add one with +";
            JLabel lbl = new JLabel(msg);
            lbl.setFont(new Font("SansSerif", Font.ITALIC, 14));
            lbl.setForeground(AppConstants.TEXT_MUTED);
            empty.add(lbl, gc);

            listPanel.add(empty);
        } else {
            for (Task t : source) {
                boolean hl = highlightTaskId != null && t.getTaskID().equals(highlightTaskId);
                listPanel.add(buildTaskRow(t, hl));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    // ── Task row ──────────────────────────────────────────────────────────────
    private JPanel buildTaskRow(Task task, boolean highlight) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        Color rowBg = highlight ? AppConstants.HIGHLIGHT_BG : AppConstants.TASK_BG;
        row.setBackground(rowBg);
        row.setBorder(highlight
            ? BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 1, 0, AppConstants.HIGHLIGHT_BORDER),
                new EmptyBorder(8, 10, 8, 10))
            : BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
                new EmptyBorder(8, 10, 8, 10)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Checkbox
        JCheckBox chk = new JCheckBox();
        chk.setBackground(rowBg);
        chk.setSelected(task.isCompleted());
        chk.addActionListener(e -> {
            TaskManager.getInstance().setCompleted(task, chk.isSelected());
            highlightTaskId = null;
            refreshList();
            if (detailSidebar != null && detailSidebar.isExpanded()) detailSidebar.showTask(task);
        });

        JLabel titleLbl = new JLabel(task.getTitle());
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleLbl.setForeground(task.isCompleted() ? AppConstants.TEXT_MUTED : AppConstants.TEXT_DARK);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.setBackground(rowBg);
        left.add(chk); left.add(titleLbl);

        // Right
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setBackground(rowBg);
        right.add(UIHelper.buildStatusBadge(task.getStatus()));

        JLabel deadlineLbl = new JLabel(task.getDeadlineStr());
        deadlineLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        deadlineLbl.setForeground(AppConstants.TEXT_MUTED);
        right.add(deadlineLbl);

        JLabel menuIcon = new JLabel("☰");
        menuIcon.setFont(new Font("SansSerif", Font.PLAIN, 13));
        menuIcon.setForeground(AppConstants.TEXT_MUTED);
        menuIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuIcon.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                e.consume();
                showContextMenu(e, task);
            }
        });
        right.add(menuIcon);

        row.add(left,  BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);

        // Click row → open detail sidebar
        MouseAdapter rowClick = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && detailSidebar != null) {
                    detailSidebar.showTask(task);
                }
            }
            public void mouseEntered(MouseEvent e) {
                if (!highlight) {
                    row.setBackground(new Color(0xEEF4FF));
                    left.setBackground(new Color(0xEEF4FF));
                    right.setBackground(new Color(0xEEF4FF));
                }
            }
            public void mouseExited(MouseEvent e) {
                if (!highlight) {
                    row.setBackground(AppConstants.TASK_BG);
                    left.setBackground(AppConstants.TASK_BG);
                    right.setBackground(AppConstants.TASK_BG);
                }
            }
        };
        row.addMouseListener(rowClick);

        return row;
    }

    // ── Context menu ──────────────────────────────────────────────────────────
    private void showContextMenu(MouseEvent e, Task task) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem details = new JMenuItem("View / Edit in Sidebar");
        details.addActionListener(ae -> { if (detailSidebar != null) detailSidebar.showTask(task); });

        JMenuItem edit = new JMenuItem("Edit (dialog)");
        edit.addActionListener(ae -> showEditDialog(task));

        JMenuItem toggle = new JMenuItem(task.isCompleted() ? "Mark as Pending" : "Mark as Completed");
        toggle.addActionListener(ae -> {
            TaskManager.getInstance().setCompleted(task, !task.isCompleted());
            refreshList();
        });

        JMenuItem delete = new JMenuItem("Delete");
        delete.setForeground(AppConstants.DANGER);
        delete.addActionListener(ae -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Delete task \"" + task.getTitle() + "\"?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                TaskManager.getInstance().deleteTask(task);
                if (detailSidebar != null && detailSidebar.isExpanded()) detailSidebar.hide();
                refreshList();
            }
        });

        menu.add(details); menu.add(edit); menu.addSeparator();
        menu.add(toggle); menu.addSeparator(); menu.add(delete);
        menu.show(e.getComponent(), e.getX(), e.getY());
    }

    // ── Add Task dialog ───────────────────────────────────────────────────────
    private void showAddTaskDialog() {
        JTextField titleField    = UIHelper.buildTextField("Task title");
        JTextArea  descArea      = UIHelper.buildTextArea();
        JTextField deadlineField = UIHelper.buildTextField("M/d/yyyy  (leave blank for none)");

        if (todayOnly) deadlineField.setText(LocalDate.now().format(Task.DATE_FMT));

        JPanel form = buildFormPanel(
            new String[]{"Title *", "Description", "Deadline"},
            new JComponent[]{titleField, UIHelper.inScroll(descArea), deadlineField}
        );

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String title = titleField.getText().trim();
            String desc  = descArea.getText().trim();
            String dl    = deadlineField.getText().trim();

            Validator.ValidationResult vr = Validator.validateTask(title, desc, dl);
            if (!vr.isValid()) {
                JOptionPane.showMessageDialog(this, vr.errorSummary(), "Validation Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (!vr.getWarnings().isEmpty()) {
                int proceed = JOptionPane.showConfirmDialog(this,
                    vr.warningSummary() + "\n\nProceed anyway?", "Warning",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (proceed != JOptionPane.YES_OPTION) continue;
            }

            Task newTask = TaskManager.getInstance().addTask(title, desc, Validator.parseDeadline(dl));
            refreshList();
            // Open sidebar for the new task
            if (detailSidebar != null) detailSidebar.showTask(newTask);
            break;
        }
    }

    // ── Edit Task dialog ──────────────────────────────────────────────────────
    private void showEditDialog(Task task) {
        JTextField titleField    = UIHelper.buildTextField("Task title");
        JTextArea  descArea      = UIHelper.buildTextArea();
        JTextField deadlineField = UIHelper.buildTextField("M/d/yyyy  (leave blank for none)");

        titleField.setText(task.getTitle());
        descArea.setText(task.getDescription());
        deadlineField.setText(task.getDeadline() != null ? task.getDeadline().format(Task.DATE_FMT) : "");

        JPanel form = buildFormPanel(
            new String[]{"Title *", "Description", "Deadline"},
            new JComponent[]{titleField, UIHelper.inScroll(descArea), deadlineField}
        );

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Edit Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String title = titleField.getText().trim();
            String desc  = descArea.getText().trim();
            String dl    = deadlineField.getText().trim();

            Validator.ValidationResult vr = Validator.validateTask(title, desc, dl);
            if (!vr.isValid()) {
                JOptionPane.showMessageDialog(this, vr.errorSummary(), "Validation Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (!vr.getWarnings().isEmpty()) {
                int proceed = JOptionPane.showConfirmDialog(this,
                    vr.warningSummary() + "\n\nProceed anyway?", "Warning",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (proceed != JOptionPane.YES_OPTION) continue;
            }

            TaskManager.getInstance().updateTask(task, title, desc, Validator.parseDeadline(dl));
            refreshList();
            if (detailSidebar != null && detailSidebar.isExpanded()) detailSidebar.showTask(task);
            break;
        }
    }

    // ── Form helper ───────────────────────────────────────────────────────────
    private JPanel buildFormPanel(String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(6, 6, 6, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]); lbl.setFont(new Font("SansSerif", Font.BOLD, 12)); form.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 1;
            fields[i].setPreferredSize(new Dimension(260, fields[i] instanceof JScrollPane ? 80 : 28));
            form.add(fields[i], gc);
        }
        return form;
    }
}
