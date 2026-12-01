package avt;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/** Interactive visual explanation of the circular array queue. */
class QueuePanel extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color BLUE_TEXT = new Color(164, 186, 255);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);
    private static final int CAPACITY = 5;
    private static final int MOVE_MILLIS = 650;

    private static final Preset[] PRESETS = {
        new Preset("Empty queue", new long[]{}, 0, "Start with an empty queue; choose Insert to add a value."),
        new Preset("Partly filled", new long[]{10, 20, 30}, 0, "Try Peek or Remove to see first in, first out."),
        new Preset("Full queue", new long[]{10, 20, 30, 40, 50}, 0, "Try Insert to see the full-queue check."),
        new Preset("Rear at end", new long[]{30, 40, 50}, 2, "Insert a value to see rear wrap from index 4 to 0."),
        new Preset("Front at end", new long[]{50, 60}, 4, "Remove a value to see front wrap from index 4 to 0."),
        new Preset("Zero and negatives", new long[]{0, -5, 12}, 0, "Zero is a value; empty slots are shown separately.")
    };
    private static final Long[] INSERT_VALUES = {10L, 20L, 30L, 40L, 50L, 60L, 0L, -5L};

    private final QueueStepper queue = new QueueStepper(CAPACITY);
    private final JComboBox<Preset> examples = new JComboBox<>(PRESETS);
    private final JComboBox<Long> insertValue = new JComboBox<>(INSERT_VALUES);
    private final JButton insert = button("Insert", false);
    private final JButton remove = button("Remove", false);
    private final JButton peek = button("Peek", false);
    private final JButton step = button("Step", true);
    private final JButton reset = button("Reset", false);
    private final JLabel hint = label("", 13, MUTED, false);
    private final JLabel status = label("", 14, TEXT, true);
    private final JTextArea message = new JTextArea(2, 30);
    private final ArrayCanvas array = new ArrayCanvas();
    private final CodePanel code = new CodePanel();
    private final JPanel workspace = transparent(new BorderLayout(16, 16));

    private QueueStepper.Operation operation;
    private QueueStepper.Step lastStep;
    private long[] displayedValues;
    private boolean[] displayedOccupied;
    private int displayedFront;
    private int displayedRear;
    private Timer animation;
    private boolean animating;
    private double progress;
    private boolean wideLayout = true;

    QueuePanel(Runnable onBack) {
        super(new BorderLayout(0, 14));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel top = transparent(new BorderLayout(0, 12));
        JPanel heading = transparent(new BorderLayout(16, 0));
        JButton back = button("Back", false);
        back.addActionListener(event -> {
            finishAnimation();
            onBack.run();
        });
        heading.add(back, BorderLayout.WEST);
        heading.add(label("Queue", 28, TEXT, true), BorderLayout.CENTER);
        status.setOpaque(true);
        status.setBackground(BLUE);
        status.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        heading.add(status, BorderLayout.EAST);

        JPanel selections = transparent(new BorderLayout(0, 5));
        JPanel selectRow = transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selectRow.add(label("Example  ", 14, MUTED, false));
        examples.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        AppTheme.styleComboBox(examples);
        examples.setPreferredSize(new Dimension(185, 32));
        examples.getAccessibleContext().setAccessibleName("Queue example");
        examples.addActionListener(event -> resetExample());
        selectRow.add(examples);
        selectRow.add(Box.createHorizontalStrut(18));
        selectRow.add(label("Insert value  ", 14, MUTED, false));
        insertValue.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        AppTheme.styleComboBox(insertValue);
        insertValue.setPreferredSize(new Dimension(80, 32));
        insertValue.getAccessibleContext().setAccessibleName("Preset value to insert");
        selectRow.add(insertValue);
        selections.add(selectRow, BorderLayout.NORTH);
        selections.add(hint, BorderLayout.SOUTH);

        JPanel operations = transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        operations.add(label("Choose operation", 14, MUTED, false));
        operations.add(insert);
        operations.add(remove);
        operations.add(peek);
        insert.addActionListener(event -> selectOperation(QueueStepper.Operation.INSERT));
        remove.addActionListener(event -> selectOperation(QueueStepper.Operation.REMOVE));
        peek.addActionListener(event -> selectOperation(QueueStepper.Operation.PEEK));
        top.add(heading, BorderLayout.NORTH);
        top.add(selections, BorderLayout.CENTER);
        top.add(operations, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        workspace.add(array, BorderLayout.CENTER);
        workspace.add(code, BorderLayout.EAST);
        workspace.setPreferredSize(new Dimension(0, 340));
        JScrollPane scroll = new JScrollPane(workspace,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        AppTheme.styleScrollPane(scroll);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                updateLayout(scroll.getViewport().getWidth());
            }
        });
        add(scroll, BorderLayout.CENTER);

        JPanel footer = transparent(new BorderLayout(18, 0));
        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setOpaque(false);
        message.setForeground(TEXT);
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        message.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        message.getAccessibleContext().setAccessibleName("Queue operation explanation");
        JPanel controls = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        reset.addActionListener(event -> resetExample());
        step.addActionListener(event -> advance());
        controls.add(reset);
        controls.add(step);
        footer.add(message, BorderLayout.CENTER);
        footer.add(controls, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        resetExample();
    }

    private void updateLayout(int width) {
        boolean wide = width >= 875;
        if (wide == wideLayout) return;
        wideLayout = wide;
        workspace.remove(code);
        code.setPreferredSize(new Dimension(wide ? 325 : 0, wide ? 340 : 218));
        workspace.add(code, wide ? BorderLayout.EAST : BorderLayout.SOUTH);
        workspace.setPreferredSize(new Dimension(0, wide ? 340 : 468));
        workspace.revalidate();
    }

    private void resetExample() {
        if (animation != null) animation.stop();
        animating = false;
        progress = 0;
        operation = null;
        lastStep = null;
        Preset example = (Preset) examples.getSelectedItem();
        queue.load(example.values(), example.front());
        captureSnapshot();
        hint.setText(example.hint());
        message.setText("Choose Insert, Remove, or Peek, then press Step.");
        code.showOperation(null, null);
        updateControls();
        array.repaint();
    }

    private void selectOperation(QueueStepper.Operation selected) {
        if (queue.isBusy() || animating) return;
        operation = selected;
        lastStep = null;
        long value = (Long) insertValue.getSelectedItem();
        queue.begin(selected, value);
        code.showOperation(selected, null);
        message.setText(selected == QueueStepper.Operation.INSERT
                ? "Insert " + value + " selected. Press Step to begin."
                : (selected == QueueStepper.Operation.REMOVE ? "Remove" : "Peek")
                        + " selected. Press Step to begin.");
        updateControls();
        array.repaint();
    }

    private void advance() {
        if (!queue.isBusy() || animating) return;
        lastStep = queue.next();
        code.showOperation(lastStep.operation(), lastStep.phase());
        message.setText(lastStep.phase() == QueueStepper.Phase.WRAP
                ? (lastStep.operation() == QueueStepper.Operation.INSERT ? "Rear" : "Front")
                    + " will wrap from index " + lastStep.fromIndex() + " to " + lastStep.toIndex()
                    + " when the operation completes."
                : lastStep.message());
        boolean move = lastStep.success() && (lastStep.phase() == QueueStepper.Phase.WRAP
                || (lastStep.phase() == QueueStepper.Phase.APPLY
                    && lastStep.operation() != QueueStepper.Operation.PEEK));
        if (move) {
            animate();
        } else {
            captureSnapshot();
            updateControls();
            array.repaint();
        }
    }

    private void animate() {
        animating = true;
        progress = 0;
        updateControls();
        long started = System.nanoTime();
        animation = new Timer(16, event -> {
            progress = Math.min(1, (System.nanoTime() - started) / 1_000_000.0 / MOVE_MILLIS);
            array.repaint();
            if (progress >= 1) finishAnimation();
        });
        animation.start();
    }

    void finishAnimation() {
        if (!animating) return;
        animation.stop();
        animating = false;
        progress = 0;
        captureSnapshot();
        updateControls();
        array.repaint();
    }

    private void captureSnapshot() {
        displayedValues = queue.values();
        displayedOccupied = new boolean[queue.capacity()];
        for (int i = 0; i < displayedOccupied.length; i++) {
            displayedOccupied[i] = queue.occupied(i);
        }
        displayedFront = queue.front();
        displayedRear = queue.rear();
        status.setText("Items: " + queue.size() + " / " + queue.capacity());
    }

    private void updateControls() {
        boolean available = !queue.isBusy() && !animating;
        insert.setEnabled(available);
        remove.setEnabled(available);
        peek.setEnabled(available);
        insertValue.setEnabled(available);
        step.setEnabled(queue.isBusy() && !animating);
        examples.setEnabled(!animating);
        reset.setEnabled(true);
    }

    private static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setBackground(primary ? BLUE : PANEL);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? new Color(55, 91, 191) : BORDER),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)));
        return button;
    }

    private record Preset(String name, long[] values, int front, String hint) {
        @Override public String toString() { return name; }
    }

    private final class ArrayCanvas extends JPanel {
        ArrayCanvas() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(0, 322));
            getAccessibleContext().setAccessibleName("Circular queue array and front and rear pointers");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(MUTED);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.drawString("CIRCULAR ARRAY", 20, 28);
            if (displayedValues == null) { g.dispose(); return; }

            double gap = 14;
            double size = Math.min(wideLayout ? 68 : 56,
                    (getWidth() - 60.0 - gap * (CAPACITY - 1)) / CAPACITY);
            double start = (getWidth() - CAPACITY * size - (CAPACITY - 1) * gap) / 2;
            double y = wideLayout ? Math.max(114, (getHeight() - size) / 2.0 - 6) : 75;
            double eased = progress * progress * (3 - 2 * progress);
            boolean movingValue = animating && lastStep.phase() == QueueStepper.Phase.APPLY
                    && lastStep.success() && lastStep.operation() != QueueStepper.Operation.PEEK;
            int movingIndex = movingValue
                    ? (lastStep.operation() == QueueStepper.Operation.INSERT ? lastStep.toIndex() : lastStep.fromIndex())
                    : -1;
            for (int i = 0; i < CAPACITY; i++) {
                double x = start + i * (size + gap);
                RoundRectangle2D box = new RoundRectangle2D.Double(x, y, size, size, 12, 12);
                g.setColor(displayedOccupied[i] ? BLUE : BACKGROUND);
                g.fill(box);
                g.setColor(displayedOccupied[i] ? new Color(55, 91, 191) : BORDER);
                g.setStroke(new BasicStroke(1.2f));
                g.draw(box);
                if (displayedOccupied[i] && i != movingIndex) {
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
                    centered(g, String.valueOf(displayedValues[i]), x + size / 2, y + size / 2 + 8, TEXT);
                } else if (!displayedOccupied[i] && i != movingIndex) {
                    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 18));
                    centered(g, "--", x + size / 2, y + size / 2 + 6, MUTED);
                }
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                centered(g, String.valueOf(i), x + size / 2, y + size + 20, MUTED);
            }
            if (movingValue) {
                double x = start + movingIndex * (size + gap);
                boolean inserting = lastStep.operation() == QueueStepper.Operation.INSERT;
                double movingY = y + (inserting ? -1 : 1) * (1 - (inserting ? eased : 1 - eased)) * 38;
                RoundRectangle2D movingBox = new RoundRectangle2D.Double(x, movingY, size, size, 12, 12);
                g.setColor(BLUE);
                g.fill(movingBox);
                g.setColor(ACCENT);
                g.setStroke(new BasicStroke(2));
                g.draw(movingBox);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
                centered(g, String.valueOf(lastStep.value()), x + size / 2, movingY + size / 2 + 8, TEXT);
            }
            double frontX = start + displayedFront * (size + gap) + size / 2;
            arrow(g, "front", frontX, y - (wideLayout ? 52 : 38), y - 6, ACCENT, false);
            double rearX = displayedRear < 0 ? start - 24 : start + displayedRear * (size + gap) + size / 2;
            arrow(g, displayedRear < 0 ? "rear = -1" : "rear", rearX,
                    y + size + (wideLayout ? 83 : 66), y + size + 27, BLUE_TEXT, true);
            if (animating && lastStep.phase() == QueueStepper.Phase.WRAP) {
                double fromX = start + lastStep.fromIndex() * (size + gap) + size / 2;
                double toX = start + lastStep.toIndex() * (size + gap) + size / 2;
                boolean front = lastStep.operation() == QueueStepper.Operation.REMOVE;
                double arcY = front ? y - 10 : y + size + 29;
                double curveY = front ? arcY - (wideLayout ? 60 : 35) : arcY + (wideLayout ? 60 : 35);
                g.setColor(front ? ACCENT : BLUE_TEXT);
                g.setStroke(new BasicStroke(2));
                g.draw(new QuadCurve2D.Double(fromX, arcY, (fromX + toX) / 2, curveY, toX, arcY));
                Path2D curveTip = new Path2D.Double();
                double angle = Math.atan2(arcY - curveY, toX - (fromX + toX) / 2);
                curveTip.moveTo(toX, arcY);
                curveTip.lineTo(toX - 9 * Math.cos(angle - 0.45), arcY - 9 * Math.sin(angle - 0.45));
                curveTip.lineTo(toX - 9 * Math.cos(angle + 0.45), arcY - 9 * Math.sin(angle + 0.45));
                curveTip.closePath();
                g.fill(curveTip);
                double t = eased;
                double dotX = (1 - t) * (1 - t) * fromX + 2 * (1 - t) * t * (fromX + toX) / 2 + t * t * toX;
                double dotY = (1 - t) * (1 - t) * arcY + 2 * (1 - t) * t * curveY + t * t * arcY;
                g.fillOval((int) dotX - 5, (int) dotY - 5, 10, 10);
            }
            g.dispose();
        }

        private void arrow(Graphics2D g, String text, double x, double labelY, double tipY,
                Color color, boolean upward) {
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            centered(g, text, x, labelY, color);
            double tailY = upward ? labelY - 17 : labelY + 7;
            g.setColor(color);
            g.setStroke(new BasicStroke(1.6f));
            g.drawLine((int) x, (int) tailY, (int) x, (int) tipY);
            Path2D tip = new Path2D.Double();
            tip.moveTo(x, tipY);
            tip.lineTo(x - 4, tipY + (upward ? 6 : -6));
            tip.lineTo(x + 4, tipY + (upward ? 6 : -6));
            tip.closePath();
            g.fill(tip);
        }

        private void centered(Graphics2D g, String text, double centerX, double baseline, Color color) {
            g.setColor(color);
            g.drawString(text, (float) (centerX - g.getFontMetrics().stringWidth(text) / 2.0), (float) baseline);
        }
    }

    private static final class CodePanel extends JPanel {
        private static final String[] INSERT = {
            "if (isFull()) return;", "if (rear == maxSize - 1)", "    rear = -1;",
            "queArray[++rear] = num;", "nItems++;"
        };
        private static final String[] REMOVE = {
            "if (isEmpty()) return 0;", "long temp = queArray[front++];", "if (front == maxSize)",
            "    front = 0;", "nItems--;", "return temp;"
        };
        private static final String[] PEEK = {"if (isEmpty()) return;", "System.out.println(queArray[front]);"};
        private QueueStepper.Operation operation;
        private QueueStepper.Phase phase;

        CodePanel() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(325, 340));
            getAccessibleContext().setAccessibleName("Queue code with current step highlighted");
        }

        void showOperation(QueueStepper.Operation operation, QueueStepper.Phase phase) {
            this.operation = operation;
            this.phase = phase;
            repaint();
        }

        private boolean highlighted(int line) {
            if (phase == null || operation == null) return false;
            if (phase == QueueStepper.Phase.CHECK) return line == 0;
            if (phase == QueueStepper.Phase.WRAP) {
                return operation == QueueStepper.Operation.INSERT ? line == 1 || line == 2 : line == 2 || line == 3;
            }
            if (operation == QueueStepper.Operation.INSERT) return line == 3 || line == 4;
            if (operation == QueueStepper.Operation.REMOVE) return line == 1 || line == 4 || line == 5;
            return line == 1;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString(operation == null ? "QUEUE OPERATIONS" : operation + "  /  QUEUE CODE", 16, 28);
            if (operation == null) {
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
                g.drawString("Choose an operation to see its code.", 16, 58);
            } else {
                String[] lines = operation == QueueStepper.Operation.INSERT ? INSERT
                        : operation == QueueStepper.Operation.REMOVE ? REMOVE : PEEK;
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                for (int i = 0; i < lines.length; i++) {
                    int baseline = 56 + i * 22;
                    if (highlighted(i)) {
                        g.setColor(BLUE);
                        g.fillRoundRect(8, baseline - 14, getWidth() - 16, 20, 4, 4);
                        g.setColor(ACCENT);
                        g.fillRect(8, baseline - 14, 3, 20);
                    }
                    g.setColor(highlighted(i) ? TEXT : MUTED);
                    g.drawString(lines[i], 18, baseline);
                }
            }
            g.dispose();
        }
    }
}
