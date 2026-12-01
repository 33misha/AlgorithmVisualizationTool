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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.util.Random;

/** Swing controls and drawing for the fixed-capacity Stack implementation. */
final class StackVisualization extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);
    private static final int CAPACITY = 8;
    private static final Random RANDOM = new Random();

    private final Runnable onBack;
    private final Stack stack = new Stack(CAPACITY);
    private final JTextField input = new JTextField("42", 8);
    private final JLabel status = new JLabel("Stack is empty. Enter a value and push it.", SwingConstants.CENTER);
    private final JLabel count = new JLabel("Items: 0 / " + CAPACITY, SwingConstants.CENTER);
    private final StackCanvas canvas = new StackCanvas();

    StackVisualization(Runnable onBack) {
        super(new BorderLayout(16, 16));
        this.onBack = onBack;
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JButton back = button("Back", false);
        back.addActionListener(event -> onBack.run());
        JLabel title = new JLabel("Stack");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        JPanel heading = new JPanel(new BorderLayout(16, 0));
        heading.setOpaque(false);
        heading.add(back, BorderLayout.WEST);
        heading.add(title, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        JPanel information = new JPanel(new BorderLayout(4, 4));
        information.setOpaque(false);
        status.setForeground(TEXT);
        status.setFont(new Font("SansSerif", Font.PLAIN, 15));
        count.setForeground(ACCENT);
        count.setFont(new Font("SansSerif", Font.BOLD, 14));
        information.add(status, BorderLayout.CENTER);
        information.add(count, BorderLayout.SOUTH);
        center.add(information, BorderLayout.NORTH);
        canvas.setPreferredSize(new Dimension(520, 390));
        center.add(canvas, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton push = button("Push", true);
        push.addActionListener(event -> pushValue());
        JButton randomPush = button("Random push", false);
        randomPush.addActionListener(event -> pushRandomValue());
        input.addActionListener(event -> pushValue());
        input.setFont(new Font("SansSerif", Font.PLAIN, 16));
        input.setToolTipText("Enter a whole number to push onto the stack");
        AppTheme.styleInput(input);
        input.getAccessibleContext().setAccessibleName("Value to push onto stack");
        JButton pop = button("Pop", false);
        pop.addActionListener(event -> popValue());
        JButton peek = button("Peek", false);
        peek.addActionListener(event -> peekValue());
        JButton reset = button("Reset", false);
        reset.addActionListener(event -> resetStack());

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.add(new JLabel("Value:"));
        controls.add(input);
        controls.add(push);
        controls.add(randomPush);
        controls.add(pop);
        controls.add(peek);
        controls.add(reset);
        add(controls, BorderLayout.SOUTH);
        for (java.awt.Component component : controls.getComponents()) {
            if (component instanceof JLabel) ((JLabel) component).setForeground(TEXT);
        }
    }

    private void pushValue() {
        if (stack.isFull()) {
            status.setText("Push blocked: the stack is full.");
            return;
        }
        try {
            long value = Long.parseLong(input.getText().trim());
            stack.push(value);
            status.setText("Pushed " + value + ". It is now at the top of the stack.");
            input.selectAll();
            refresh();
        } catch (NumberFormatException exception) {
            status.setText("Enter a whole number before pushing.");
            input.requestFocusInWindow();
        }
    }

    private void pushRandomValue() {
        if (stack.isFull()) {
            status.setText("Push blocked: the stack is full.");
            return;
        }
        long value = RANDOM.nextInt(201) - 100;
        stack.push(value);
        status.setText("Randomly pushed " + value + " onto the top of the stack.");
        refresh();
    }

    private void popValue() {
        if (stack.isEmpty()) {
            status.setText("Pop blocked: the stack is empty.");
            return;
        }
        long value = stack.pop();
        status.setText("Popped " + value + " from the top of the stack.");
        refresh();
    }

    private void peekValue() {
        if (stack.isEmpty()) {
            status.setText("Peek blocked: the stack is empty.");
            return;
        }
        status.setText("Top value is " + stack.peek() + ". Peek leaves it on the stack.");
    }

    private void resetStack() {
        while (!stack.isEmpty()) stack.pop();
        status.setText("Stack reset. Enter a value and push it.");
        refresh();
    }

    private void refresh() {
        count.setText("Items: " + stack.size() + " / " + stack.capacity());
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

    private final class StackCanvas extends JPanel {
        StackCanvas() {
            setBackground(PANEL);
            setBorder(BorderFactory.createLineBorder(BORDER));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int boxWidth = Math.min(270, getWidth() - 80);
            int boxHeight = Math.min(38, Math.max(28, (getHeight() - 50) / CAPACITY));
            int x = (getWidth() - boxWidth) / 2;
            int bottom = getHeight() - 26;
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            for (int i = 0; i < CAPACITY; i++) {
                int y = bottom - (i + 1) * boxHeight;
                boolean occupied = i < stack.size();
                g.setColor(occupied ? BLUE : BACKGROUND);
                g.fillRoundRect(x, y, boxWidth, boxHeight - 3, 7, 7);
                g.setColor(occupied ? (i == stack.size() - 1 ? ACCENT : new Color(55, 91, 191)) : BORDER);
                g.drawRoundRect(x, y, boxWidth, boxHeight - 3, 7, 7);
                g.setColor(MUTED);
                g.drawString("[" + i + "]", x - 30, y + boxHeight / 2 + 4);
                if (occupied) {
                    String value = Long.toString(stack.valueAt(i));
                    g.setColor(TEXT);
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    int textX = x + (boxWidth - g.getFontMetrics().stringWidth(value)) / 2;
                    g.drawString(value, textX, y + boxHeight / 2 + 5);
                }
            }
            if (!stack.isEmpty()) {
                int topY = bottom - stack.size() * boxHeight;
                g.setColor(ACCENT);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.drawString("TOP", x + boxWidth + 12, topY + boxHeight / 2 + 4);
            }
            g.dispose();
        }
    }
}
