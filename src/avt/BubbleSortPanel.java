package avt;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** The Swing presentation of the book's neighboring-comparison bubble sort. */
class BubbleSortPanel extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color BLUE_TEXT = new Color(164, 186, 255);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);
    private static final int COMPARE_MILLIS = 160;
    private static final int SWAP_MILLIS = 650;

    private static final Preset[] PRESETS = {
        new Preset("Mixed values", new long[] {7, 3, 9, 2, 5, 1, 8},
                "Follow a mix of swaps and pairs that stay in place."),
        new Preset("Book example", new long[] {77, 99, 44, 55, 22, 88, 11, 0, 66, 33},
                "The ten values from Lafore's bubble sort example."),
        new Preset("Already sorted", new long[] {1, 2, 3, 4, 5, 6},
                "No swaps needed. The book's loops still compare every pair in every pass."),
        new Preset("Reverse order", new long[] {6, 5, 4, 3, 2, 1},
                "Every comparison needs a swap: the most work for these loops."),
        new Preset("Duplicate values", new long[] {4, 2, 4, 1, 2, 4},
                "A/B/C tags track equal values. Equal neighbors never swap."),
        new Preset("Negative values and zero", new long[] {0, -3, 5, -1, 2, -5},
                "The same comparison works for negative values and zero."),
        new Preset("Two values", new long[] {2, 1},
                "One comparison: see why the final pass must run while out > 0."),
        new Preset("All equal", new long[] {3, 3, 3, 3, 3},
                "Strictly greater means equal values keep their original order.")
    };

    private final JComboBox<Preset> presets = new JComboBox<>(PRESETS);
    private final JLabel presetHint = new JLabel();
    private final JLabel comparisons = new JLabel("Comparisons: 0");
    private final JTextArea message = new JTextArea(2, 30);
    private final JButton step = button("Step", true);
    private final JButton reset = button("Reset", false);
    private final ArrayCanvas array = new ArrayCanvas();
    private final CodePanel code = new CodePanel();
    private final JPanel workspace = new JPanel(new BorderLayout(16, 16));
    private final BubbleSortStepper sort = new BubbleSortStepper(PRESETS[0].values());
    private long[] displayedValues;
    private String[] tags;
    private BubbleSortStepper.Step lastStep;
    private Timer animation;
    private double progress;
    private boolean animating;
    private boolean wideLayout = true;

    BubbleSortPanel(Runnable onBack) {
        super(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel top = transparent(new BorderLayout(0, 16));
        JPanel heading = transparent(new BorderLayout(16, 0));
        JButton back = button("Back", false);
        back.addActionListener(event -> {
            finishPendingSwap();
            onBack.run();
        });
        heading.add(back, BorderLayout.WEST);
        heading.add(label("Bubble Sort", 28, TEXT, true), BorderLayout.CENTER);
        comparisons.setForeground(TEXT);
        comparisons.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        comparisons.setOpaque(true);
        comparisons.setBackground(BLUE);
        comparisons.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        heading.add(comparisons, BorderLayout.EAST);

        JPanel examples = transparent(new BorderLayout(0, 8));
        JPanel selection = transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selection.add(label("Example  ", 14, MUTED, false));
        presets.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        AppTheme.styleComboBox(presets);
        presets.setPreferredSize(new Dimension(235, 32));
        presets.getAccessibleContext().setAccessibleName("Bubble sort example");
        presets.addActionListener(event -> resetExample());
        selection.add(presets);
        presetHint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        presetHint.setForeground(MUTED);
        examples.add(selection, BorderLayout.NORTH);
        examples.add(presetHint, BorderLayout.SOUTH);
        top.add(heading, BorderLayout.NORTH);
        top.add(examples, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        workspace.setOpaque(false);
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
        message.getAccessibleContext().setAccessibleName("Comparison explanation");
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
        if (wide == wideLayout) {
            return;
        }
        wideLayout = wide;
        workspace.remove(code);
        code.setPreferredSize(new Dimension(wide ? 325 : 0, wide ? 340 : 228));
        workspace.add(code, wide ? BorderLayout.EAST : BorderLayout.SOUTH);
        workspace.setPreferredSize(new Dimension(0, wide ? 340 : 566));
        workspace.revalidate();
    }

    private void resetExample() {
        if (animation != null) {
            animation.stop();
        }
        animating = false;
        progress = 0;
        lastStep = null;
        Preset preset = (Preset) presets.getSelectedItem();
        sort.reset(preset.values());
        displayedValues = sort.values();
        tags = new String[displayedValues.length];
        for (int i = 0; i < tags.length; i++) {
            int total = 0;
            int previous = 0;
            for (int j = 0; j < tags.length; j++) {
                if (displayedValues[j] == displayedValues[i]) {
                    total++;
                    if (j < i) previous++;
                }
            }
            tags[i] = total > 1 ? String.valueOf((char) ('A' + previous)) : "";
        }
        presetHint.setText(preset.hint());
        comparisons.setText("Comparisons: 0");
        message.setText("Press Step to compare the two values under the in arrows.");
        step.setText("Step");
        step.setEnabled(!sort.isFinished());
        code.highlight(0, 1);
        array.repaint();
    }

    private void advance() {
        if (animating || sort.isFinished()) {
            return;
        }
        lastStep = sort.next();
        comparisons.setText("Comparisons: " + sort.comparisonCount());
        code.highlight(3, 4);
        if (lastStep.swapped()) {
            animating = true;
            progress = 0;
            step.setEnabled(false);
            message.setText(lastStep.leftValue() + " > " + lastStep.rightValue() + ". Swap these neighbors.");
            long started = System.nanoTime();
            animation = new Timer(16, event -> {
                double elapsed = (System.nanoTime() - started) / 1_000_000.0;
                progress = Math.max(0, Math.min(1, (elapsed - COMPARE_MILLIS) / SWAP_MILLIS));
                if (elapsed >= COMPARE_MILLIS) {
                    code.highlight(5);
                }
                array.repaint();
                if (progress >= 1) {
                    finishPendingSwap();
                }
            });
            animation.start();
        } else {
            finishComparison();
        }
        array.repaint();
    }

    /** Finish a pending move before leaving the screen so its positions stay consistent. */
    void finishPendingSwap() {
        if (!animating) {
            return;
        }
        animation.stop();
        String tag = tags[lastStep.left()];
        tags[lastStep.left()] = tags[lastStep.right()];
        tags[lastStep.right()] = tag;
        displayedValues = sort.values();
        progress = 0;
        animating = false;
        finishComparison();
    }

    private void finishComparison() {
        String explanation;
        if (lastStep.swapped()) {
            explanation = "Swapped " + lastStep.leftValue() + " and " + lastStep.rightValue() + ".";
        } else if (lastStep.leftValue() == lastStep.rightValue()) {
            explanation = "Equal values: keep their order.";
        } else {
            explanation = lastStep.leftValue() + " < " + lastStep.rightValue() + ". Already in order; no swap.";
        }
        if (lastStep.finished()) {
            explanation += " Sorted!";
            code.highlight(8);
            step.setText("Sorted");
        } else if (lastStep.passFinished()) {
            explanation += " Pass complete. Next pass ends at index " + sort.out() + ".";
        }
        message.setText(explanation);
        step.setEnabled(!sort.isFinished());
        array.repaint();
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
                BorderFactory.createEmptyBorder(11, 20, 11, 20)));
        return button;
    }

    private record Preset(String name, long[] values, String hint) {
        @Override
        public String toString() {
            return name;
        }
    }

    private final class ArrayCanvas extends JPanel {
        ArrayCanvas() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(0, 322));
            getAccessibleContext().setAccessibleName("Bubble sort array and index arrows");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString("ARRAY", 20, 28);
            if (displayedValues == null) {
                g.dispose();
                return;
            }
            int count = displayedValues.length;
            double gap = 10;
            double size = Math.min(62, (getWidth() - 36.0 - gap * (count - 1)) / count);
            double startX = (getWidth() - count * size - (count - 1) * gap) / 2.0;
            double y = Math.max(112, (getHeight() - size) / 2.0 - 16);
            int left = lastStep == null ? sort.in() : lastStep.left();
            int right = left + 1;
            int out = lastStep == null ? sort.out() : lastStep.out();
            boolean finished = sort.isFinished() && !animating;
            double eased = progress * progress * (3 - 2 * progress);
            for (int i = 0; i < count; i++) {
                double x = startX + i * (size + gap);
                g.setColor(BACKGROUND);
                g.draw(new RoundRectangle2D.Double(x, y, size, size, 12, 12));
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                centered(g, String.valueOf(i), x + size / 2, y + size + 40, MUTED);
                if (!animating || (i != left && i != right)) {
                    drawBox(g, i, x, y, size, !finished && (i == left || i == right));
                }
            }
            if (animating) {
                double leftX = startX + left * (size + gap);
                double rightX = startX + right * (size + gap);
                double lift = Math.sin(Math.PI * eased) * (size + 12) * 0.56;
                drawBox(g, left, leftX + (rightX - leftX) * eased, y - lift, size, true);
                drawBox(g, right, rightX - (rightX - leftX) * eased, y + lift, size, true);
            }
            if (!finished) {
                double leftX = startX + left * (size + gap) + size / 2;
                double rightX = startX + right * (size + gap) + size / 2;
                arrow(g, "in", leftX, y - 76, y - 43, ACCENT, false);
                arrow(g, "in + 1", rightX, y - 76, y - 43, ACCENT, false);
                double outX = startX + out * (size + gap) + size / 2;
                arrow(g, "out", outX, y + size + 88, y + size + 51, BLUE_TEXT, true);
            }
            g.dispose();
        }

        private void drawBox(Graphics2D g, int index, double x, double y, double size, boolean active) {
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, size, size, 12, 12);
            g.setColor(active ? BLUE : BACKGROUND);
            g.fill(box);
            g.setColor(active ? ACCENT : BORDER);
            g.setStroke(new BasicStroke(active ? 2 : 1));
            g.draw(box);
            boolean tagged = !tags[index].isEmpty();
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) Math.min(23, size * 0.42)));
            centered(g, String.valueOf(displayedValues[index]), x + size / 2,
                    y + size / 2 + (tagged ? 1 : 8), TEXT);
            if (tagged) {
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                centered(g, tags[index], x + size / 2, y + size - 9, active ? ACCENT : MUTED);
            }
        }

        private void arrow(Graphics2D g, String name, double x, double labelY,
                double tipY, Color color, boolean upward) {
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            centered(g, name, x, labelY, color);
            double tailY = upward ? labelY - 18 : labelY + 7;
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
            g.drawString(text, (float) (centerX - g.getFontMetrics().stringWidth(text) / 2.0),
                    (float) baseline);
        }
    }

    private static final class CodePanel extends JPanel {
        private static final String[] LINES = {
            "for (out = currentLength - 1;",
            "     out > 0; out--) {",
            "    for (in = 0; in < out; in++) {",
            "        if (sortedArray[in] >",
            "            sortedArray[in + 1]) {",
            "            swap(in, in + 1);",
            "        }",
            "    }",
            "}"
        };
        private int[] highlighted = {0, 1};

        CodePanel() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(325, 340));
            getAccessibleContext().setAccessibleName("Bubble sort code with current line highlighted");
        }

        void highlight(int... lines) {
            highlighted = lines;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString("THE BOOK'S LOOPS", 16, 28);
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            for (int i = 0; i < LINES.length; i++) {
                boolean active = false;
                for (int line : highlighted) active |= line == i;
                int baseline = 56 + i * 19;
                if (active) {
                    g.setColor(BLUE);
                    g.fillRoundRect(8, baseline - 14, getWidth() - 16, 19, 4, 4);
                    g.setColor(ACCENT);
                    g.fillRect(8, baseline - 14, 3, 19);
                }
                g.setColor(active ? TEXT : MUTED);
                g.drawString(LINES[i], 18, baseline);
            }
            g.dispose();
        }
    }
}
