package avt;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Swing view for inserting at either end and deleting from the head. */
final class LinkedListVisualization extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);

    private final Runnable onBack;
    private final LinkedList list = new LinkedList();
    private final JTextField input = new JTextField("42", 8);
    private final JLabel status = new JLabel("Enter a value to add the first node.", SwingConstants.CENTER);
    private final ListCanvas canvas = new ListCanvas();

    LinkedListVisualization(Runnable onBack) {
        super(new BorderLayout(16, 16));
        this.onBack = onBack;
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JButton back = button("Back", false);
        back.addActionListener(event -> onBack.run());
        JLabel title = new JLabel("Linked List");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        JPanel heading = new JPanel(new BorderLayout(16, 0));
        heading.setOpaque(false);
        heading.add(back, BorderLayout.WEST);
        heading.add(title, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        status.setFont(new Font("SansSerif", Font.PLAIN, 15));
        status.setForeground(TEXT);
        center.add(status, BorderLayout.NORTH);
        JScrollPane scroller = new JScrollPane(canvas,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        AppTheme.styleScrollPane(scroller);
        scroller.setBorder(BorderFactory.createLineBorder(BORDER));
        scroller.getViewport().setBackground(PANEL);
        center.add(scroller, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton insertFirst = button("Insert first", true);
        insertFirst.addActionListener(event -> insert(true));
        JButton insertLast = button("Insert last", true);
        insertLast.addActionListener(event -> insert(false));
        input.addActionListener(event -> insert(false));
        input.setFont(new Font("SansSerif", Font.PLAIN, 16));
        AppTheme.styleInput(input);
        input.getAccessibleContext().setAccessibleName("Value to insert in linked list");
        JButton deleteFirst = button("Delete first", false);
        deleteFirst.addActionListener(event -> deleteFirst());
        JButton reset = button("Reset", false);
        reset.addActionListener(event -> resetList());

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        JLabel valueLabel = new JLabel("Value:");
        valueLabel.setForeground(TEXT);
        controls.add(valueLabel);
        controls.add(input);
        controls.add(insertFirst);
        controls.add(insertLast);
        controls.add(deleteFirst);
        controls.add(reset);
        add(controls, BorderLayout.SOUTH);
    }

    private void insert(boolean atFirst) {
        final long value;
        try {
            value = Long.parseLong(input.getText().trim());
        } catch (NumberFormatException exception) {
            status.setText("Enter a whole number before inserting.");
            input.requestFocusInWindow();
            return;
        }
        if (atFirst) {
            list.insertFirst(value);
            status.setText("Inserted " + value + " at the first node.");
        } else {
            list.insertLast(value);
            status.setText("Inserted " + value + " at the last node.");
        }
        input.selectAll();
        refresh();
    }

    private void deleteFirst() {
        if (list.isEmpty()) {
            status.setText("Delete blocked: the list is empty.");
            return;
        }
        status.setText("Deleted " + list.deleteFirst() + " from the first node.");
        refresh();
    }

    private void resetList() {
        list.clear();
        status.setText("List reset. Enter a value to add the first node.");
        refresh();
    }

    private void refresh() {
        canvas.revalidate();
        canvas.repaint();
    }

    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(TEXT);
        button.setBackground(primary ? BLUE : PANEL);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? new Color(55, 91, 191) : BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        return button;
    }

    private final class ListCanvas extends JPanel {
        private static final int MIN_NODE_WIDTH = 112;
        private static final int NODE_HEIGHT = 68;
        private static final int GAP = 66;
        private static final int NEXT_WIDTH = 49;
        private final Font valueFont = new Font("SansSerif", Font.BOLD, 16);

        ListCanvas() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(720, 300));
        }

        @Override
        public Dimension getPreferredSize() {
            int requiredWidth = 64 + list.size() * (nodeWidth() + GAP);
            return new Dimension(Math.max(720, requiredWidth), 300);
        }

        /** Leave enough room for every value, including the full long range. */
        private int nodeWidth() {
            int widestValue = 0;
            java.awt.FontMetrics metrics = getFontMetrics(valueFont);
            for (int i = 0; i < list.size(); i++) {
                widestValue = Math.max(widestValue, metrics.stringWidth(Long.toString(list.valueAt(i))));
            }
            return Math.max(MIN_NODE_WIDTH, widestValue + NEXT_WIDTH + 20);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (list.isEmpty()) {
                g.setColor(MUTED);
                g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                String message = "Empty list";
                g.drawString(message, (getWidth() - g.getFontMetrics().stringWidth(message)) / 2,
                        getHeight() / 2);
                g.dispose();
                return;
            }

            int y = (getHeight() - NODE_HEIGHT) / 2;
            int startX = 32;
            int nodeWidth = nodeWidth();
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            for (int i = 0; i < list.size(); i++) {
                int x = startX + i * (nodeWidth + GAP);
                g.setColor(BLUE);
                g.fillRoundRect(x, y, nodeWidth, NODE_HEIGHT, 12, 12);
                g.setColor(ACCENT);
                g.drawRoundRect(x, y, nodeWidth, NODE_HEIGHT, 12, 12);
                g.setColor(TEXT);
                g.drawString("data", x + 13, y + 18);
                g.drawString("next", x + nodeWidth - 39, y + 18);
                g.setColor(ACCENT);
                g.drawLine(x + nodeWidth - NEXT_WIDTH, y + 7, x + nodeWidth - NEXT_WIDTH, y + NODE_HEIGHT - 7);
                String value = Long.toString(list.valueAt(i));
                g.setColor(TEXT);
                g.setFont(valueFont);
                g.drawString(value, x + (nodeWidth - NEXT_WIDTH - g.getFontMetrics().stringWidth(value)) / 2,
                        y + 45);
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                if (i < list.size() - 1) {
                    int fromX = x + nodeWidth + 8;
                    int toX = x + nodeWidth + GAP - 8;
                    int midY = y + NODE_HEIGHT / 2;
                    g.setColor(TEXT);
                    g.drawLine(fromX, midY, toX, midY);
                    g.drawLine(toX - 8, midY - 6, toX, midY);
                    g.drawLine(toX - 8, midY + 6, toX, midY);
                } else {
                    g.setColor(MUTED);
                    g.drawString("null", x + nodeWidth + 10, y + NODE_HEIGHT / 2 + 4);
                }
                if (i == 0) {
                    g.setColor(ACCENT);
                    g.drawString("first", x + 4, y - 12);
                }
                if (i == list.size() - 1) {
                    g.setColor(ACCENT);
                    g.drawString("last", x + nodeWidth - 34, y - 12);
                }
                g.setColor(MUTED);
                String nodeLabel = "node " + i;
                g.drawString(nodeLabel, x + (nodeWidth - g.getFontMetrics().stringWidth(nodeLabel)) / 2,
                        y + NODE_HEIGHT + 18);
            }
            g.dispose();
        }
    }
}
