package avt;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Shared colors for input controls on the dark visualization screens. */
final class AppTheme {
    static final Color PANEL = new Color(29, 38, 56);
    static final Color BLUE = new Color(0x002080);
    static final Color TEXT = new Color(238, 243, 250);
    static final Color MUTED = new Color(166, 180, 198);
    static final Color BORDER = new Color(55, 69, 91);

    private AppTheme() { }

    static void styleInput(JTextField field) {
        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(BLUE);
        field.setSelectedTextColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    static void styleComboBox(JComboBox<?> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new BasicArrowButton(SwingConstants.SOUTH, PANEL, BORDER, MUTED, PANEL);
                arrow.setBorder(BorderFactory.createLineBorder(BORDER));
                return arrow;
            }
        });
        combo.setBackground(PANEL);
        combo.setForeground(TEXT);
        combo.setBorder(BorderFactory.createLineBorder(BORDER));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public boolean isOpaque() {
                // Paint the selected item on its dark background, including
                // inside the combo box's current-value renderer pane.
                return true;
            }

            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setBackground(selected ? BLUE : PANEL);
                setForeground(combo.isEnabled() ? TEXT : MUTED);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
    }

    static void styleScrollPane(JScrollPane pane) {
        styleScrollBar(pane.getVerticalScrollBar());
        styleScrollBar(pane.getHorizontalScrollBar());
        pane.getViewport().setBackground(PANEL);
        pane.setBackground(PANEL);
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setBackground(PANEL);
        bar.setForeground(BORDER);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int orientation) {
                return arrow(orientation);
            }

            @Override protected JButton createIncreaseButton(int orientation) {
                return arrow(orientation);
            }

            private JButton arrow(int orientation) {
                JButton button = new BasicArrowButton(orientation, PANEL, PANEL, MUTED, PANEL);
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setPreferredSize(new Dimension(14, 14));
                return button;
            }

            @Override protected void paintTrack(Graphics g, JComponent component, Rectangle bounds) {
                g.setColor(PANEL);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override protected void paintThumb(Graphics g, JComponent component, Rectangle bounds) {
                if (bounds.isEmpty() || !component.isEnabled()) return;
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(isThumbRollover() ? MUTED : BORDER);
                copy.fillRoundRect(bounds.x + 2, bounds.y + 2,
                        Math.max(1, bounds.width - 4), Math.max(1, bounds.height - 4), 8, 8);
                copy.dispose();
            }
        });
    }
}
