package avt;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.text.DefaultHighlighter;

/** The supplied selection-sort visualization, adapted to the project's step controls. */
final class SelectionSortVisualization extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Preset[] PRESETS = {
        new Preset("Mixed values", new long[]{7, 3, 9, 2, 5, 1, 8}),
        new Preset("Already sorted", new long[]{1, 2, 3, 4, 5, 6}),
        new Preset("Reverse order", new long[]{6, 5, 4, 3, 2, 1}),
        new Preset("Duplicate values", new long[]{4, 2, 4, 1, 2, 4}),
        new Preset("Negative values and zero", new long[]{0, -3, 5, -1, 2, -5}),
        new Preset("Two values", new long[]{2, 1})
    };
    private static final String CODE = "for (out = 0; out < size - 1; out++) {\n"
            + "    min = out;\n"
            + "    for (in = out + 1; in < size; in++) {\n"
            + "        if (values[in] < values[min])\n"
            + "            min = in;\n"
            + "    }\n"
            + "    swap(out, min);\n"
            + "}";

    private final JComboBox<Preset> presets = new JComboBox<>(PRESETS);
    private final JLabel status = new JLabel();
    private final JLabel comparisons = new JLabel();
    private final JButton stepButton = button("Step", true);
    private final Canvas canvas = new Canvas();
    private final JTextArea code = new JTextArea(CODE);
    private final JScrollPane codeScroll = new JScrollPane(code);
    private final JPanel workspace = transparent(new BorderLayout(16, 16));
    private List<Step> steps = new ArrayList<>();
    private int stepIndex;
    private int comparisonCount;
    private Step current;
    private Step movingTo;
    private Timer timer;
    private double progress;
    private boolean wideLayout = true;

    SelectionSortVisualization(Runnable onBack) {
        super(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel heading = transparent(new BorderLayout(16, 0));
        JButton back = button("Back", false);
        back.addActionListener(event -> { stop(); onBack.run(); });
        heading.add(back, BorderLayout.WEST);
        JLabel title = new JLabel("Selection Sort");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        title.setForeground(TEXT);
        heading.add(title, BorderLayout.CENTER);
        comparisons.setForeground(TEXT);
        comparisons.setOpaque(true);
        comparisons.setBackground(BLUE);
        comparisons.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        heading.add(comparisons, BorderLayout.EAST);

        JPanel selection = transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel example = new JLabel("Example  ");
        example.setForeground(MUTED);
        selection.add(example);
        presets.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        AppTheme.styleComboBox(presets);
        presets.setPreferredSize(new Dimension(235, 32));
        presets.addActionListener(event -> start());
        selection.add(presets);
        JPanel top = transparent(new BorderLayout(0, 14));
        top.add(heading, BorderLayout.NORTH);
        top.add(selection, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        code.setEditable(false);
        code.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        code.setBackground(PANEL);
        code.setForeground(TEXT);
        code.setMargin(new Insets(16, 14, 16, 14));
        code.setText(CODE);
        AppTheme.styleScrollPane(codeScroll);
        codeScroll.setBorder(null);
        codeScroll.setPreferredSize(new Dimension(325, 250));
        workspace.add(canvas, BorderLayout.CENTER);
        workspace.add(codeScroll, BorderLayout.EAST);
        workspace.setPreferredSize(new Dimension(0, 290));
        JScrollPane scroll = new JScrollPane(workspace,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        AppTheme.styleScrollPane(scroll);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                updateLayout(scroll.getViewport().getWidth());
            }
        });
        add(scroll, BorderLayout.CENTER);

        JPanel footer = transparent(new BorderLayout(10, 0));
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        status.setForeground(TEXT);
        footer.add(status, BorderLayout.CENTER);
        JPanel controls = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton reset = button("Reset", false);
        reset.addActionListener(event -> start());
        stepButton.addActionListener(event -> showNextStep());
        controls.add(reset);
        controls.add(stepButton);
        footer.add(controls, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        start();
    }

    private void updateLayout(int width) {
        boolean wide = width >= 875;
        if (wide == wideLayout) return;
        wideLayout = wide;
        workspace.remove(codeScroll);
        codeScroll.setPreferredSize(new Dimension(wide ? 325 : 0, wide ? 250 : 200));
        workspace.add(codeScroll, wide ? BorderLayout.EAST : BorderLayout.SOUTH);
        workspace.setPreferredSize(new Dimension(0, wide ? 290 : 500));
        workspace.revalidate();
    }

    void start() {
        if (timer != null) timer.stop();
        movingTo = null;
        progress = 0;
        long[] values = ((Preset) presets.getSelectedItem()).values().clone();
        steps = buildSteps(values);
        stepIndex = 0;
        comparisonCount = 0;
        comparisons.setText("Comparisons: 0");
        current = new Step(values, -1, -1, -1, 0, "Choose Step to find the minimum.");
        status.setText(current.message);
        stepButton.setText("Step");
        stepButton.setEnabled(true);
        code.getHighlighter().removeAllHighlights();
        canvas.repaint();
    }

    void stop() {
        if (timer != null) timer.stop();
        if (movingTo != null) {
            current = movingTo;
            movingTo = null;
            progress = 0;
            stepButton.setEnabled(stepIndex < steps.size());
            canvas.repaint();
        }
    }

    private void showNextStep() {
        if (movingTo != null || stepIndex >= steps.size()) return;
        Step next = steps.get(stepIndex++);
        status.setText(next.message);
        if (next.message.startsWith("Compare")) {
            comparisons.setText("Comparisons: " + ++comparisonCount);
        }
        highlight(next.scan >= 0 ? (next.message.startsWith("Compare") ? 3 : 4) : 6);
        int differences = 0;
        for (int i = 0; i < next.values.length; i++) {
            if (next.values[i] != current.values[i]) differences++;
        }
        if (differences == 2) {
            movingTo = next;
            stepButton.setEnabled(false);
            long start = System.nanoTime();
            timer = new Timer(16, event -> {
                progress = Math.min(1, (System.nanoTime() - start) / 650_000_000.0);
                canvas.repaint();
                if (progress >= 1) stop();
            });
            timer.start();
        } else {
            current = next;
            canvas.repaint();
            if (stepIndex == steps.size()) {
                stepButton.setText("Sorted");
                stepButton.setEnabled(false);
            }
        }
    }

    private void highlight(int line) {
        try {
            code.getHighlighter().removeAllHighlights();
            int start = code.getLineStartOffset(line);
            int end = code.getLineEndOffset(line);
            code.getHighlighter().addHighlight(start, end,
                    new DefaultHighlighter.DefaultHighlightPainter(BLUE));
        } catch (javax.swing.text.BadLocationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private List<Step> buildSteps(long[] input) {
        List<Step> result = new ArrayList<>();
        long[] work = input.clone();
        for (int out = 0; out < work.length - 1; out++) {
            int min = out;
            for (int in = out + 1; in < work.length; in++) {
                result.add(new Step(work.clone(), out, in, min, out,
                        "Compare " + work[in] + " with minimum " + work[min] + "."));
                if (work[in] < work[min]) {
                    min = in;
                    result.add(new Step(work.clone(), out, in, min, out,
                            work[min] + " is the new minimum."));
                }
            }
            if (min != out) {
                long temp = work[out]; work[out] = work[min]; work[min] = temp;
            }
            result.add(new Step(work.clone(), out, -1, min, out + 1,
                    min == out ? "The minimum is already in position " + out + "."
                            : "Place " + work[out] + " into position " + out + "."));
        }
        result.add(new Step(work.clone(), -1, -1, -1, work.length, "Done! The values are sorted."));
        return result;
    }

    private static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout); panel.setOpaque(false); return panel;
    }
    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setForeground(TEXT);
        button.setBackground(primary ? BLUE : PANEL);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 69, 91)),
                BorderFactory.createEmptyBorder(11, 20, 11, 20)));
        return button;
    }
    private record Preset(String name, long[] values) {
        @Override public String toString() { return name; }
    }
    private record Step(long[] values, int active, int scan, int minimum,
                        int sortedCount, String message) { }

    private final class Canvas extends JPanel {
        Canvas() { setBackground(PANEL); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (current == null) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int count = current.values.length;
            double gap = 9;
            double size = Math.min(58, (getWidth() - 36.0 - gap * (count - 1)) / count);
            double start = (getWidth() - count * size - (count - 1) * gap) / 2;
            double y = (getHeight() - size) / 2.0;
            int first = -1, second = -1;
            if (movingTo != null) {
                for (int i = 0; i < count; i++) {
                    if (current.values[i] != movingTo.values[i]) {
                        if (first < 0) first = i; else second = i;
                    }
                }
            }
            for (int i = 0; i < count; i++) {
                double x = start + i * (size + gap);
                if (i != first && i != second) draw(g, x, y, size, current.values[i],
                        i == current.scan || i == current.minimum || i == current.active, i < current.sortedCount);
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                centered(g, "[" + i + "]", x + size / 2, y + size + 25, MUTED);
                String pointer = (i == current.active ? "out " : "")
                        + (i == current.scan ? "in " : "") + (i == current.minimum ? "min" : "");
                if (!pointer.isBlank()) {
                    double center = x + size / 2;
                    centered(g, pointer.trim(), center, y - 15, ACCENT);
                    g.setColor(ACCENT);
                    g.drawLine((int) center, (int) y - 11, (int) center, (int) y - 4);
                    g.drawLine((int) center - 3, (int) y - 7, (int) center, (int) y - 4);
                    g.drawLine((int) center + 3, (int) y - 7, (int) center, (int) y - 4);
                }
            }
            if (movingTo != null && second >= 0) {
                double eased = progress * progress * (3 - 2 * progress);
                double firstX = start + first * (size + gap);
                double secondX = start + second * (size + gap);
                double lift = Math.sin(Math.PI * eased) * 35;
                draw(g, firstX + (secondX - firstX) * eased, y - lift, size, current.values[first], true, false);
                draw(g, secondX - (secondX - firstX) * eased, y + lift, size, current.values[second], true, false);
            }
            g.dispose();
        }
        private void draw(Graphics2D g, double x, double y, double size, long value, boolean active, boolean sorted) {
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, size, size, 10, 10);
            g.setColor(active ? BLUE : sorted ? new Color(36, 76, 78) : BACKGROUND);
            g.fill(box);
            g.setColor(active || sorted ? ACCENT : new Color(55, 69, 91));
            g.draw(box);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
            centered(g, Long.toString(value), x + size / 2, y + size / 2 + 6, TEXT);
        }
        private void centered(Graphics2D g, String text, double x, double y, Color color) {
            g.setColor(color);
            g.drawString(text, (float) (x - g.getFontMetrics().stringWidth(text) / 2.0), (float) y);
        }
    }
}
