package ui;

import model.Task;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * UIHelper.java — Static factory methods for shared UI components.
 */
public class UIHelper {

    public static JPanel buildHeader(String title, Runnable plusAction) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppConstants.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(10, 14, 10, 14)
        ));
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(AppConstants.TEXT_DARK);
        header.add(label, BorderLayout.WEST);

        if (plusAction != null) {
            JButton plus = new JButton("+");
            plus.setFont(new Font("SansSerif", Font.BOLD, 18));
            plus.setForeground(AppConstants.TEXT_DARK);
            plus.setBackground(AppConstants.HEADER_BG);
            plus.setBorderPainted(false);
            plus.setFocusPainted(false);
            plus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            plus.setToolTipText("Add new item");
            plus.addActionListener(e -> plusAction.run());
            plus.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { plus.setForeground(AppConstants.ACCENT); }
                public void mouseExited(MouseEvent e)  { plus.setForeground(AppConstants.TEXT_DARK); }
            });
            header.add(plus, BorderLayout.EAST);
        }
        return header;
    }

    public static JTextField buildTextField(String placeholder) {
        JTextField field = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(AppConstants.TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, getInsets().left + 2, getHeight()/2 + getFont().getSize()/2 - 2);
                }
            }
        };
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR),
            new EmptyBorder(6, 8, 6, 8)
        ));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        return field;
    }

    public static JTextArea buildTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(Color.WHITE);
        area.setForeground(AppConstants.TEXT_DARK);
        area.setCaretColor(AppConstants.ACCENT);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
        return area;
    }

    public static JLabel buildStatusBadge(Task.Status status) {
        String text; Color bg;
        switch (status) {
            case COMPLETED: text = "✔ Completed"; bg = AppConstants.STATUS_COMPLETED; break;
            case OVERDUE:   text = "⚠ Overdue";   bg = AppConstants.STATUS_OVERDUE;   break;
            default:        text = "● Pending";    bg = AppConstants.STATUS_PENDING;   break;
        }
        JLabel badge = new JLabel(" " + text + " ");
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setForeground(Color.WHITE);
        badge.setBackground(bg);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(2, 6, 2, 6));
        return badge;
    }

    public static JScrollPane inScroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_CLR));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }
}
