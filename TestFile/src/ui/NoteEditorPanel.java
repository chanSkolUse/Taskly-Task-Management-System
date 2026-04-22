package ui;

import manager.NoteManager;
import model.Note;
import util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

/**
 * NoteEditorPanel.java — Full note editor with formatting toolbar and validation.
 */
public class NoteEditorPanel extends JPanel {

    private final Note note;
    private final JTextField titleField;
    private final JTextPane  contentPane;

    public NoteEditorPanel(Note note, Runnable onBack, Runnable onDelete) {
        this.note = note;
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG);

        titleField  = buildTitleField();
        contentPane = buildContentPane();

        add(buildHeader(onBack),   BorderLayout.NORTH);
        add(buildBody(),           BorderLayout.CENTER);
        add(buildFooter(onDelete), BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader(Runnable onBack) {
        JPanel h = new JPanel(new BorderLayout(8, 0));
        h.setBackground(AppConstants.HEADER_BG);
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER_CLR),
            new EmptyBorder(10, 14, 10, 14)));

        JButton backBtn = headerBtn("← Back", AppConstants.ACCENT, AppConstants.HEADER_BG);
        backBtn.addActionListener(e -> { if (trySave()) onBack.run(); });
        backBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { backBtn.setForeground(new Color(0x1A60A0)); }
            public void mouseExited(MouseEvent e)  { backBtn.setForeground(AppConstants.ACCENT); }
        });

        JLabel heading = new JLabel("Edit Note", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setForeground(AppConstants.TEXT_DARK);

        JButton saveBtn = headerBtn("Save", Color.WHITE, AppConstants.ACCENT);
        saveBtn.addActionListener(e -> { if (trySave()) flashSaved(saveBtn); });

        h.add(backBtn, BorderLayout.WEST);
        h.add(heading, BorderLayout.CENTER);
        h.add(saveBtn, BorderLayout.EAST);
        return h;
    }

    private JButton headerBtn(String text, Color fg, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(fg); b.setBackground(bg);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Body ──────────────────────────────────────────────────────────────────
    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AppConstants.BG);
        body.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel swatch = buildSwatch();
        body.add(swatch, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBackground(AppConstants.BG);
        center.add(buildMetaRow(), BorderLayout.NORTH);

        JPanel editorStack = new JPanel(new BorderLayout(0, 6));
        editorStack.setBackground(AppConstants.BG);

        // Title row (compact)
        JPanel titleRow = new JPanel(new BorderLayout(6, 0));
        titleRow.setBackground(AppConstants.BG);
        JLabel titleLbl = new JLabel("Title");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        titleLbl.setForeground(AppConstants.TEXT_MUTED);
        titleRow.add(titleLbl, BorderLayout.WEST);
        titleRow.add(titleField, BorderLayout.CENTER);
        editorStack.add(titleRow, BorderLayout.NORTH);

        // Content block (fills all remaining space)
        JPanel contentBlock = new JPanel(new BorderLayout(0, 4));
        contentBlock.setBackground(AppConstants.BG);
        contentBlock.add(buildToolbar(), BorderLayout.NORTH);
        JScrollPane contentScroll = new JScrollPane(contentPane);
        contentScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_CLR));
        contentBlock.add(contentScroll, BorderLayout.CENTER);
        contentBlock.add(buildColorPicker(swatch), BorderLayout.SOUTH);
        editorStack.add(contentBlock, BorderLayout.CENTER);

        center.add(editorStack, BorderLayout.CENTER);
        body.add(center, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildSwatch() {
        JPanel swatch = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(note.getColor()); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
        };
        swatch.setPreferredSize(new Dimension(0, 8));
        swatch.setOpaque(false);
        return swatch;
    }

    private JPanel buildMetaRow() {
        JPanel meta = new JPanel(new GridLayout(1, 3, 10, 0));
        meta.setBackground(AppConstants.BG);
        meta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR), new EmptyBorder(6, 10, 6, 10)));
        meta.add(metaLabel("ID",       note.getNoteID().substring(0, 8) + "…"));
        meta.add(metaLabel("Created",  note.getDateCreatedStr().substring(0, 10)));
        meta.add(metaLabel("Modified", note.getDateModifiedStr().substring(0, 10)));
        return meta;
    }

    private JPanel metaLabel(String key, String value) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(AppConstants.BG);
        JLabel k = new JLabel(key);   k.setFont(new Font("SansSerif", Font.BOLD, 10));  k.setForeground(AppConstants.TEXT_MUTED);
        JLabel v = new JLabel(value); v.setFont(new Font("SansSerif", Font.PLAIN, 11)); v.setForeground(AppConstants.TEXT_DARK);
        p.add(k, BorderLayout.NORTH); p.add(v, BorderLayout.SOUTH); return p;
    }

    private JTextField buildTitleField() {
        JTextField f = new JTextField(note.getTitle());
        f.setFont(new Font("SansSerif", Font.BOLD, 16));
        f.setBackground(Color.WHITE); f.setForeground(AppConstants.TEXT_DARK);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR), new EmptyBorder(5, 10, 5, 10)));
        f.setPreferredSize(new Dimension(0, 36));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return f;
    }

    private JTextPane buildContentPane() {
        JTextPane pane = new JTextPane();
        pane.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pane.setBackground(Color.WHITE); pane.setForeground(AppConstants.TEXT_DARK);
        pane.setCaretColor(AppConstants.ACCENT);
        pane.setBorder(new EmptyBorder(8, 10, 8, 10));
        pane.setText(note.getContent());
        return pane;
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));
        bar.setBackground(new Color(0xEEEEEE));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR), new EmptyBorder(2, 4, 2, 4)));

        String[] fontFamilies = {"SansSerif", "Serif", "Monospaced"};
        JComboBox<String> fontBox = new JComboBox<>(fontFamilies);
        fontBox.setPreferredSize(new Dimension(110, 24));
        fontBox.setFont(new Font("SansSerif", Font.PLAIN, 11));
        fontBox.setToolTipText("Font family");
        fontBox.addActionListener(e -> applyFontFamily((String) fontBox.getSelectedItem()));
        bar.add(fontBox);

        Integer[] sizes = {10, 11, 12, 13, 14, 16, 18, 20, 24, 28, 32};
        JComboBox<Integer> sizeBox = new JComboBox<>(sizes);
        sizeBox.setSelectedItem(13);
        sizeBox.setPreferredSize(new Dimension(56, 24));
        sizeBox.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sizeBox.setToolTipText("Font size");
        sizeBox.addActionListener(e -> applyFontSize((Integer) sizeBox.getSelectedItem()));
        bar.add(sizeBox);

        bar.add(vSep());

        JButton boldBtn = tBtn("B", "Bold"); boldBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        boldBtn.addActionListener(e -> toggleAttr(StyleConstants.Bold)); bar.add(boldBtn);

        JButton italBtn = tBtn("I", "Italic"); italBtn.setFont(new Font("SansSerif", Font.ITALIC, 13));
        italBtn.addActionListener(e -> toggleAttr(StyleConstants.Italic)); bar.add(italBtn);

        JButton underBtn = tBtn("U̲", "Underline");
        underBtn.addActionListener(e -> toggleAttr(StyleConstants.Underline)); bar.add(underBtn);

        JButton strikeBtn = tBtn("S̶", "Strikethrough");
        strikeBtn.addActionListener(e -> toggleAttr(StyleConstants.StrikeThrough)); bar.add(strikeBtn);

        bar.add(vSep());

        JButton bulletBtn = tBtn("• List", "Bullet point");
        bulletBtn.addActionListener(e -> insertAtCaret("• ")); bar.add(bulletBtn);

        JButton numBtn = tBtn("1. List", "Numbered item");
        numBtn.addActionListener(e -> insertNumbered()); bar.add(numBtn);

        bar.add(vSep());

        JButton colorBtn = tBtn("A▾", "Text colour");
        colorBtn.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Pick text colour", AppConstants.TEXT_DARK);
            if (c != null) applyColor(c);
        });
        bar.add(colorBtn);

        JButton clearBtn = tBtn("✕ Clear", "Clear formatting");
        clearBtn.addActionListener(e -> clearFormatting()); bar.add(clearBtn);

        return bar;
    }

    // ── Formatting ────────────────────────────────────────────────────────────
    private void toggleAttr(Object attr) {
        int s = contentPane.getSelectionStart(), e = contentPane.getSelectionEnd();
        if (s == e) return;
        AttributeSet cur = contentPane.getStyledDocument().getCharacterElement(s).getAttributes();
        SimpleAttributeSet sas = new SimpleAttributeSet();
        if      (attr == StyleConstants.Bold)          StyleConstants.setBold(sas,          !StyleConstants.isBold(cur));
        else if (attr == StyleConstants.Italic)        StyleConstants.setItalic(sas,        !StyleConstants.isItalic(cur));
        else if (attr == StyleConstants.Underline)     StyleConstants.setUnderline(sas,     !StyleConstants.isUnderline(cur));
        else if (attr == StyleConstants.StrikeThrough) StyleConstants.setStrikeThrough(sas, !StyleConstants.isStrikeThrough(cur));
        contentPane.getStyledDocument().setCharacterAttributes(s, e - s, sas, false);
        contentPane.requestFocus();
    }

    private void applyFontFamily(String family) {
        int s = contentPane.getSelectionStart(), e = contentPane.getSelectionEnd();
        if (s == e) return;
        SimpleAttributeSet sas = new SimpleAttributeSet();
        StyleConstants.setFontFamily(sas, family);
        contentPane.getStyledDocument().setCharacterAttributes(s, e - s, sas, false);
        contentPane.requestFocus();
    }

    private void applyFontSize(int size) {
        int s = contentPane.getSelectionStart(), e = contentPane.getSelectionEnd();
        if (s == e) return;
        SimpleAttributeSet sas = new SimpleAttributeSet();
        StyleConstants.setFontSize(sas, size);
        contentPane.getStyledDocument().setCharacterAttributes(s, e - s, sas, false);
        contentPane.requestFocus();
    }

    private void applyColor(Color color) {
        int s = contentPane.getSelectionStart(), e = contentPane.getSelectionEnd();
        if (s == e) return;
        SimpleAttributeSet sas = new SimpleAttributeSet();
        StyleConstants.setForeground(sas, color);
        contentPane.getStyledDocument().setCharacterAttributes(s, e - s, sas, false);
        contentPane.requestFocus();
    }

    private void clearFormatting() {
        int s = contentPane.getSelectionStart(), e = contentPane.getSelectionEnd();
        if (s == e) return;
        SimpleAttributeSet sas = new SimpleAttributeSet();
        StyleConstants.setBold(sas, false); StyleConstants.setItalic(sas, false);
        StyleConstants.setUnderline(sas, false); StyleConstants.setStrikeThrough(sas, false);
        StyleConstants.setForeground(sas, AppConstants.TEXT_DARK);
        StyleConstants.setFontFamily(sas, "SansSerif"); StyleConstants.setFontSize(sas, 13);
        contentPane.getStyledDocument().setCharacterAttributes(s, e - s, sas, true);
        contentPane.requestFocus();
    }

    private void insertAtCaret(String text) {
        try { contentPane.getDocument().insertString(contentPane.getCaretPosition(), text, null); }
        catch (BadLocationException ignored) {}
    }

    private void insertNumbered() {
        try {
            int pos = contentPane.getCaretPosition();
            String t = contentPane.getText();
            int count = 1;
            for (String l : t.substring(0, pos).split("\n")) if (l.matches("^\\d+\\..*")) count++;
            int ls = t.lastIndexOf('\n', pos - 1) + 1;
            contentPane.setCaretPosition(ls);
            contentPane.getDocument().insertString(ls, count + ". ", null);
        } catch (BadLocationException ignored) {}
    }

    // ── Colour picker ─────────────────────────────────────────────────────────
    private JPanel buildColorPicker(JPanel swatch) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row.setBackground(AppConstants.BG);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppConstants.BORDER_CLR), new EmptyBorder(4, 6, 4, 6)));
        JLabel lbl = new JLabel("Colour:  "); lbl.setFont(new Font("SansSerif", Font.PLAIN, 12)); lbl.setForeground(AppConstants.TEXT_MUTED);
        row.add(lbl);
        for (Color c : AppConstants.NOTE_PALETTE) {
            JButton chip = new JButton() {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(c); g2.fillOval(0, 0, getWidth(), getHeight());
                    if (note.getColor().equals(c)) { g2.setColor(AppConstants.TEXT_DARK); g2.setStroke(new BasicStroke(2.5f)); g2.drawOval(1,1,getWidth()-3,getHeight()-3); }
                    g2.dispose();
                }
            };
            chip.setPreferredSize(new Dimension(22, 22));
            chip.setOpaque(false); chip.setContentAreaFilled(false); chip.setBorderPainted(false);
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> { note.setColor(c); swatch.repaint(); row.repaint(); });
            row.add(chip);
        }
        return row;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter(Runnable onDelete) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        footer.setBackground(AppConstants.BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppConstants.BORDER_CLR));
        JButton delBtn = new JButton("🗑  Delete Note");
        delBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        delBtn.setForeground(AppConstants.DANGER); delBtn.setBackground(AppConstants.BG);
        delBtn.setFocusPainted(false); delBtn.setBorder(BorderFactory.createLineBorder(AppConstants.DANGER));
        delBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { delBtn.setBackground(new Color(0xFFF0F0)); }
            public void mouseExited(MouseEvent e)  { delBtn.setBackground(AppConstants.BG); }
        });
        delBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + note.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) onDelete.run();
        });
        footer.add(delBtn);
        return footer;
    }

    // ── Validate + save ───────────────────────────────────────────────────────
    /** Returns true if save succeeded (validation passed). */
    private boolean trySave() {
        String title   = titleField.getText().trim();
        String content = contentPane.getText();
        Validator.ValidationResult vr = Validator.validateNote(title, content);
        if (!vr.isValid()) {
            JOptionPane.showMessageDialog(this, vr.errorSummary(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        NoteManager.getInstance().updateNote(note,
            title.isEmpty() ? note.getTitle() : title,
            content, note.getColor());
        return true;
    }

    private void flashSaved(JButton btn) {
        String ot = btn.getText(); Color ob = btn.getBackground();
        btn.setText("✓ Saved"); btn.setBackground(AppConstants.SUCCESS);
        new Timer(1400, e -> { btn.setText(ot); btn.setBackground(ob); ((Timer)e.getSource()).stop(); }).start();
    }

    // ── Toolbar helpers ───────────────────────────────────────────────────────
    private JButton tBtn(String label, String tip) {
        JButton b = new JButton(label);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12)); b.setFocusPainted(false); b.setToolTipText(tip);
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(AppConstants.BORDER_CLR), new EmptyBorder(2, 5, 2, 5)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(0xDDEEFF)); }
            public void mouseExited(MouseEvent e)  { b.setBackground(Color.WHITE); }
        });
        return b;
    }

    private JSeparator vSep() {
        JSeparator s = new JSeparator(SwingConstants.VERTICAL);
        s.setPreferredSize(new Dimension(1, 20)); s.setForeground(AppConstants.BORDER_CLR); return s;
    }
}
