package ui;

import manager.TaskManager;
import model.Task;
import util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * TaskDetailSidebar.java
 * -----------------------
 * A collapsible right-side panel that slides in/out to display and edit
 * the full details of the currently selected task.
 *
 * Features:
 *   - Slides in when a task is selected (animated width transition)
 *   - Shows all fields: ID, title, description, status, deadline, created
 *   - All fields are editable inline (title, description, deadline, status)
 *   - Save button persists changes via TaskManager
 *   - "×" button collapses the sidebar
 *   - Mark Complete / Mark Pending toggle button
 */
public class TaskDetailSidebar extends JPanel {

    private static final int EXPANDED_WIDTH  = 280;
    private static final int COLLAPSED_WIDTH = 0;
    private static final int ANIM_STEP       = 20;
    private static final int ANIM_DELAY_MS   = 12;

    private Task currentTask;
    private Runnable  onTaskUpdated;   // callback → refreshes InboxPanel list
    private boolean   expanded = false;
    private Timer     animTimer;

    // ── Editable fields ───────────────────────────────────────────────────────
    private JTextField titleField;
    private JTextArea  descArea;
    private JTextField deadlineField;
    private JComboBox<Task.Status> statusBox;

    // ── Static labels (non-editable) ─────────────────────────────────────────
    private JLabel idLabel;
    private JLabel createdLabel;

    // ── Dynamic badge ─────────────────────────────────────────────────────────
    private JLabel statusBadge;

    // ── Content panel (hidden when collapsed) ────────────────────────────────
    private JPanel contentPanel;

    public TaskDetailSidebar(Runnable onTaskUpdated) {
        this.onTaskUpdated = onTaskUpdated;
        setLayout(new BorderLayout());
        setBackground(AppConstants.DETAIL_BG);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, AppConstants.BORDER_CLR));
        setPreferredSize(new Dimension(COLLAPSED_WIDTH, 0));

        contentPanel = buildContent();
        add(contentPanel, BorderLayout.CENTER);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /** Show the sidebar with the given task loaded. */
    public void showTask(Task task) {
        this.currentTask = task;
        populateFields();
        if (!expanded) animateTo(EXPANDED_WIDTH);
    }

    /** Collapse the sidebar. */
    public void hide() {
        if (expanded) animateTo(COLLAPSED_WIDTH);
    }

    public boolean isExpanded() { return expanded; }

    // ── Build content ─────────────────────────────────────────────────────────

    private JPanel buildContent() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppConstants.DETAIL_BG);

        // Header
        panel.add(buildSidebarHeader(), BorderLayout.NORTH);

        // Scrollable fields
        JPanel fields = buildFields();
        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AppConstants.DETAIL_BG);
        panel.add(scroll, BorderLayout.CENTER);

        // Footer buttons
        panel.add(buildFooter(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSidebarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppConstants.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(10, 14, 10, 10)
        ));

        JLabel title = new JLabel("Task Details");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(AppConstants.TEXT_DARK);
        header.add(title, BorderLayout.WEST);

        JButton closeBtn = new JButton("×");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        closeBtn.setForeground(AppConstants.TEXT_MUTED);
        closeBtn.setBackground(AppConstants.HEADER_BG);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> hide());
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(AppConstants.DANGER); }
            public void mouseExited(MouseEvent e)  { closeBtn.setForeground(AppConstants.TEXT_MUTED); }
        });
        header.add(closeBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFields() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppConstants.DETAIL_BG);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 0, 4, 0);
        gc.gridx  = 0; gc.weightx = 1;

        // ID (read-only)
        idLabel = readOnlyLabel("—");
        p.add(fieldBlock("Task ID", idLabel), gc); gc.gridy++;

        // Status badge
        statusBadge = new JLabel(" Pending ");
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        statusBadge.setForeground(Color.WHITE);
        statusBadge.setBackground(AppConstants.STATUS_PENDING);
        statusBadge.setOpaque(true);
        statusBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
        p.add(fieldBlock("Status", statusBadge), gc); gc.gridy++;

        // Title (editable)
        titleField = new JTextField();
        titleField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR),
            new EmptyBorder(4, 6, 4, 6)));
        p.add(fieldBlock("Title *", titleField), gc); gc.gridy++;

        // Deadline (editable)
        deadlineField = new JTextField();
        deadlineField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deadlineField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR),
            new EmptyBorder(4, 6, 4, 6)));
        p.add(fieldBlock("Deadline (M/d/yyyy)", deadlineField), gc); gc.gridy++;

        // Mark as combo
        statusBox = new JComboBox<>(Task.Status.values());
        statusBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        p.add(fieldBlock("Set Status", statusBox), gc); gc.gridy++;

        // Description (editable)
        descArea = new JTextArea(5, 1);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(new EmptyBorder(4, 6, 4, 6));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_CLR));
        descScroll.setPreferredSize(new Dimension(0, 100));
        p.add(fieldBlock("Description", descScroll), gc); gc.gridy++;

        // Created (read-only)
        createdLabel = readOnlyLabel("—");
        p.add(fieldBlock("Created", createdLabel), gc); gc.gridy++;

        // Push remaining space down
        gc.weighty = 1;
        p.add(Box.createVerticalGlue(), gc);

        return p;
    }

    private JPanel fieldBlock(String label, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, 3));
        block.setBackground(AppConstants.DETAIL_BG);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(AppConstants.TEXT_MUTED);
        block.add(lbl,   BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private JLabel readOnlyLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(AppConstants.TEXT_MUTED);
        return l;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 6));
        footer.setBackground(AppConstants.DETAIL_BG);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(10, 12, 10, 12)
        ));

        JButton saveBtn = new JButton("💾  Save Changes");
        saveBtn.setBackground(AppConstants.ACCENT);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> saveChanges(saveBtn));

        JButton deleteBtn = new JButton("🗑  Delete Task");
        deleteBtn.setBackground(new Color(0xFFF0F0));
        deleteBtn.setForeground(AppConstants.DANGER);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorder(BorderFactory.createLineBorder(AppConstants.DANGER));
        deleteBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> deleteTask());

        footer.add(saveBtn);
        footer.add(deleteBtn);
        return footer;
    }

    // ── Populate / Save ───────────────────────────────────────────────────────

    private void populateFields() {
        if (currentTask == null) return;
        idLabel.setText(currentTask.getTaskID().substring(0, 8) + "…");
        createdLabel.setText(currentTask.getDateCreatedStr());
        titleField.setText(currentTask.getTitle());
        descArea.setText(currentTask.getDescription());
        deadlineField.setText(currentTask.getDeadline() != null
            ? currentTask.getDeadline().format(Task.DATE_FMT) : "");
        statusBox.setSelectedItem(currentTask.getStatus());

        // Update badge
        updateStatusBadge(currentTask.getStatus());
    }

    private void updateStatusBadge(Task.Status s) {
        switch (s) {
            case COMPLETED:
                statusBadge.setText(" ✔ Completed "); statusBadge.setBackground(AppConstants.STATUS_COMPLETED); break;
            case OVERDUE:
                statusBadge.setText(" ⚠ Overdue ");   statusBadge.setBackground(AppConstants.STATUS_OVERDUE);   break;
            default:
                statusBadge.setText(" ● Pending ");    statusBadge.setBackground(AppConstants.STATUS_PENDING);   break;
        }
    }

    private void saveChanges(JButton saveBtn) {
        if (currentTask == null) return;

        String title      = titleField.getText().trim();
        String desc       = descArea.getText();
        String deadlineStr = deadlineField.getText().trim();

        // Validate
        Validator.ValidationResult vr = Validator.validateTask(title, desc, deadlineStr);
        if (!vr.isValid()) {
            JOptionPane.showMessageDialog(this, vr.errorSummary(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!vr.getWarnings().isEmpty()) {
            int proceed = JOptionPane.showConfirmDialog(this,
                vr.warningSummary() + "\n\nProceed anyway?", "Warning",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (proceed != JOptionPane.YES_OPTION) return;
        }

        // Apply status from combo
        Task.Status chosenStatus = (Task.Status) statusBox.getSelectedItem();

        TaskManager.getInstance().updateTask(
            currentTask, title, desc, Validator.parseDeadline(deadlineStr));
        currentTask.setStatus(chosenStatus);
        TaskManager.getInstance().setCompleted(currentTask, chosenStatus == Task.Status.COMPLETED);

        updateStatusBadge(currentTask.getStatus());

        // Flash save button
        String orig = saveBtn.getText(); Color origBg = saveBtn.getBackground();
        saveBtn.setText("✓ Saved!"); saveBtn.setBackground(AppConstants.SUCCESS);
        new Timer(1400, e2 -> { saveBtn.setText(orig); saveBtn.setBackground(origBg); ((Timer)e2.getSource()).stop(); }).start();

        if (onTaskUpdated != null) onTaskUpdated.run();
    }

    private void deleteTask() {
        if (currentTask == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete \"" + currentTask.getTitle() + "\"?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        TaskManager.getInstance().deleteTask(currentTask);
        currentTask = null;
        hide();
        if (onTaskUpdated != null) onTaskUpdated.run();
    }

    // ── Slide animation ───────────────────────────────────────────────────────

    private void animateTo(int targetWidth) {
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        expanded = (targetWidth == EXPANDED_WIDTH);

        animTimer = new Timer(ANIM_DELAY_MS, null);
        animTimer.addActionListener(e -> {
            int current = getPreferredSize().width;
            int next;
            if (current < targetWidth) {
                next = Math.min(current + ANIM_STEP, targetWidth);
            } else {
                next = Math.max(current - ANIM_STEP, targetWidth);
            }
            setPreferredSize(new Dimension(next, 0));
            revalidate();
            if (next == targetWidth) animTimer.stop();
        });
        animTimer.start();
    }
}
