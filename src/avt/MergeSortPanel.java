package avt;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;

/** Step-by-step visualization of the book's top-down merge sort. */
class MergeSortPanel extends JPanel {
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BLUE = new Color(0x002080);
    private static final Color BLUE_TEXT = new Color(164, 186, 255);
    private static final Color ACCENT = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);
    private static final int MOVE_MILLIS = 650;
    private static final int COMPARE_MILLIS = 160;

    private static final Preset[] PRESETS = {
        new Preset("Mixed values", new long[]{7, 3, 5, 1}, "Follow splits, comparisons, and merging on four values."),
        new Preset("Console example", new long[]{12, 27, 23, 92, 65, 22, 34, 19, 29, 99},
                "The ten values from your Merge Sort console playground."),
        new Preset("Already sorted", new long[]{1, 2, 3, 4, 5, 6}, "Sorted values are still split and merged."),
        new Preset("Reverse order", new long[]{6, 5, 4, 3, 2, 1}, "Watch descending values merge into ascending order."),
        new Preset("Negative values and zero", new long[]{0, -3, 5, -1, 2, -5},
                "Negative values and zero follow the same comparisons."),
        new Preset("Two values", new long[]{2, 1}, "One split and one comparison form a complete merge.")
    };

    private final JComboBox<Preset> presets = new JComboBox<>(PRESETS);
    private final JLabel presetHint = label("", 13, MUTED, false);
    private final JLabel comparisons = label("Comparisons: 0", 14, TEXT, true);
    private final JTextArea message = new JTextArea(2, 30);
    private final JButton step = button("Step", true);
    private final JButton reset = button("Reset", false);
    private final MergeSortStepper sort = new MergeSortStepper(PRESETS[0].values());
    private final ArrayCanvas array = new ArrayCanvas();
    private final MergeSortTree tree = new MergeSortTree();
    private final JScrollPane treeScroll = new JScrollPane(tree,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    private final CodePanel code = new CodePanel();
    private final JPanel workspace = transparent(new BorderLayout(16, 16));
    private final JPanel visuals = transparent(new BorderLayout(0, 8));
    private MergeSortStepper.Step lastStep;
    private long[] shownValues;
    private long[] shownWorkspace;
    private int shownWorkspaceSize;
    private int shownWorkspaceLower = -1;
    private int shownWorkspaceUpper = -1;
    private Timer animation;
    private boolean animating;
    private double progress;
    private boolean wideLayout = true;

    MergeSortPanel(Runnable onBack) {
        super(new BorderLayout(0, 16));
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
        heading.add(label("Merge Sort", 28, TEXT, true), BorderLayout.CENTER);
        comparisons.setOpaque(true);
        comparisons.setBackground(BLUE);
        comparisons.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        heading.add(comparisons, BorderLayout.EAST);

        JPanel examples = transparent(new BorderLayout(0, 6));
        JPanel selection = transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selection.add(label("Example  ", 14, MUTED, false));
        presets.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        AppTheme.styleComboBox(presets);
        presets.setPreferredSize(new Dimension(235, 32));
        presets.getAccessibleContext().setAccessibleName("Merge sort example");
        presets.addActionListener(event -> resetExample());
        selection.add(presets);
        examples.add(selection, BorderLayout.NORTH);
        examples.add(presetHint, BorderLayout.SOUTH);
        top.add(heading, BorderLayout.NORTH);
        top.add(examples, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        visuals.add(array, BorderLayout.NORTH);
        AppTheme.styleScrollPane(treeScroll);
        treeScroll.setBorder(null);
        treeScroll.getViewport().setBackground(PANEL);
        treeScroll.getHorizontalScrollBar().setUnitIncrement(18);
        visuals.add(treeScroll, BorderLayout.CENTER);
        workspace.add(visuals, BorderLayout.CENTER);
        workspace.add(code, BorderLayout.EAST);
        workspace.setPreferredSize(new Dimension(0, 454));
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

        JPanel footer = transparent(new BorderLayout(18, 0));
        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setOpaque(false);
        message.setForeground(TEXT);
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        message.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        message.getAccessibleContext().setAccessibleName("Merge sort step explanation");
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
        workspace.add(code, wide ? BorderLayout.EAST : BorderLayout.SOUTH);
        updateWorkspaceSize();
    }

    private void resetExample() {
        if (animation != null) animation.stop();
        animating = false;
        progress = 0;
        lastStep = null;
        Preset preset = (Preset) presets.getSelectedItem();
        sort.reset(preset.values());
        captureSnapshot();
        updateTree();
        presetHint.setText(preset.hint());
        message.setText("Press Step to split the array, then merge the smaller sections.");
        code.highlight(null);
        step.setText("Step");
        step.setEnabled(!sort.isFinished());
        array.repaint();
    }

    private void advance() {
        if (animating || sort.isFinished()) return;
        lastStep = sort.next();
        comparisons.setText("Comparisons: " + sort.comparisonCount());
        message.setText(lastStep.message());
        code.highlight(lastStep);
        // Mark a section merged only after its copy-back animation is finished.
        if (lastStep.phase() != MergeSortStepper.Phase.COPY_BACK) updateTree();
        if (lastStep.phase() == MergeSortStepper.Phase.COMPARE_COPY
                || lastStep.phase() == MergeSortStepper.Phase.REMAINING_COPY
                || lastStep.phase() == MergeSortStepper.Phase.COPY_BACK) {
            // A new merge reuses workspace from index zero; hide the previous merge's contents.
            if (lastStep.phase() != MergeSortStepper.Phase.COPY_BACK
                    && (shownWorkspaceLower != lastStep.lower() || shownWorkspaceUpper != lastStep.upper())) {
                shownWorkspaceSize = 0;
                shownWorkspaceLower = lastStep.lower();
                shownWorkspaceUpper = lastStep.upper();
            }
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
        int delay = lastStep.phase() == MergeSortStepper.Phase.COMPARE_COPY ? COMPARE_MILLIS : 0;
        animation = new Timer(16, event -> {
            double elapsed = (System.nanoTime() - started) / 1_000_000.0;
            progress = Math.max(0, Math.min(1, (elapsed - delay) / MOVE_MILLIS));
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
        updateTree();
        updateControls();
        array.repaint();
    }

    private void captureSnapshot() {
        shownValues = sort.values();
        shownWorkspace = sort.workspace();
        shownWorkspaceSize = sort.workspaceSize();
        shownWorkspaceLower = sort.workspaceLower();
        shownWorkspaceUpper = sort.workspaceUpper();
        comparisons.setText("Comparisons: " + sort.comparisonCount());
    }

    private void updateControls() {
        step.setEnabled(!sort.isFinished() && !animating);
        step.setText(sort.isFinished() && !animating ? "Sorted" : "Step");
        if (sort.isFinished() && !animating) {
            message.setText("Merged section [" + lastStep.lower() + "] - [" + lastStep.upper()
                    + "]. Merge Sort complete.");
        }
    }

    private void updateTree() {
        Set<String> split = new HashSet<>();
        Set<String> merged = new HashSet<>();
        for (MergeSortStepper.Node node : sort.nodes()) {
            String key = node.lower() + ":" + node.upper();
            if (node.split()) split.add(key);
            if (node.merged() || (node.revealed() && node.lower() == node.upper())) merged.add(key);
        }
        tree.updateTree(sort.values().length, lastStep == null ? -1 : lastStep.lower(),
                lastStep == null ? -1 : lastStep.upper(), split, merged);
        updateWorkspaceSize();
    }

    private void updateWorkspaceSize() {
        int treeHeight = tree.getPreferredSize().height + 18;
        treeScroll.setPreferredSize(new Dimension(0, treeHeight));
        int visualsHeight = array.getPreferredSize().height + 8 + treeHeight;
        code.setPreferredSize(new Dimension(wideLayout ? 325 : 0, wideLayout ? visualsHeight : 340));
        workspace.setPreferredSize(new Dimension(0, visualsHeight + (wideLayout ? 0 : 356)));
        workspace.revalidate();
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
        @Override public String toString() { return name; }
    }

    private final class ArrayCanvas extends JPanel {
        ArrayCanvas() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(0, 205));
            getAccessibleContext().setAccessibleName("Merge sort source array and temporary workspace");
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (shownValues == null || shownValues.length == 0) { g.dispose(); return; }
            int count = shownValues.length;
            double gap = count > 8 ? 5 : 9;
            double size = Math.min(42, (getWidth() - 36.0 - gap * (count - 1)) / count);
            double start = (getWidth() - count * size - (count - 1) * gap) / 2.0;
            double arrayY = 46;
            double workspaceY = 125;
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString("ARRAY", 18, 20);
            g.drawString("WORKSPACE", 18, 116);
            boolean copyBack = animating && lastStep.phase() == MergeSortStepper.Phase.COPY_BACK;
            for (int i = 0; i < count; i++) {
                double x = start + i * (size + gap);
                boolean active = lastStep != null && i >= lastStep.lower() && i <= lastStep.upper();
                drawBox(g, x, arrayY, size, String.valueOf(shownValues[i]), active, false);
                drawBox(g, x, workspaceY, size,
                        i < shownWorkspaceSize ? String.valueOf(shownWorkspace[i]) : "--",
                        i < shownWorkspaceSize, true);
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                centered(g, "[" + i + "]", x + size / 2, arrayY + size + 16, MUTED);
                centered(g, "[" + i + "]", x + size / 2, workspaceY + size + 16, MUTED);
            }
            if (lastStep != null && (lastStep.phase() == MergeSortStepper.Phase.COMPARE_COPY
                    || lastStep.phase() == MergeSortStepper.Phase.REMAINING_COPY)) {
                if (lastStep.leftIndex() >= 0) pointer(g, "lowPtr", start, size, gap, lastStep.leftIndex(), arrayY - 9, ACCENT, false);
                if (lastStep.rightIndex() >= 0) pointer(g, "highPtr", start, size, gap, lastStep.rightIndex(), arrayY - 9, BLUE_TEXT, true);
                if (lastStep.workspaceIndex() >= 0) {
                    double x = start + lastStep.workspaceIndex() * (size + gap) + size / 2;
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
                    centered(g, "j", x, workspaceY + size + 30, ACCENT);
                }
            }
            if (animating) {
                double eased = progress * progress * (3 - 2 * progress);
                if (copyBack) {
                    for (int i = 0; i < lastStep.upper() - lastStep.lower() + 1; i++) {
                        double fromX = start + i * (size + gap);
                        double toX = start + (lastStep.lower() + i) * (size + gap);
                        drawBox(g, fromX + (toX - fromX) * eased,
                                workspaceY + (arrayY - workspaceY) * eased,
                                size, String.valueOf(shownWorkspace[i]), true, false);
                    }
                } else {
                    double fromX = start + lastStep.sourceIndex() * (size + gap);
                    double toX = start + lastStep.workspaceIndex() * (size + gap);
                    drawBox(g, fromX + (toX - fromX) * eased,
                            arrayY + (workspaceY - arrayY) * eased,
                            size, String.valueOf(lastStep.value()), true, false);
                }
            }
            g.dispose();
        }

        private void drawBox(Graphics2D g, double x, double y, double size,
                String value, boolean active, boolean workspace) {
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, size, size, 10, 10);
            g.setColor(active ? BLUE : BACKGROUND);
            g.fill(box);
            g.setColor(active ? (workspace ? ACCENT : new Color(55, 91, 191)) : BORDER);
            g.setStroke(new BasicStroke(1.2f));
            g.draw(box);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) Math.max(12, Math.min(20, size * 0.40))));
            centered(g, value, x + size / 2, y + size / 2 + 7, value.equals("--") ? MUTED : TEXT);
        }

        private void pointer(Graphics2D g, String text, double start, double size, double gap,
                int index, double tipY, Color color, boolean lowerLabel) {
            double x = start + index * (size + gap) + size / 2;
            double labelY = lowerLabel ? tipY - 18 : tipY - 29;
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
            centered(g, text, x, labelY, color);
            g.setColor(color);
            g.drawLine((int) x, (int) (labelY + 4), (int) x, (int) tipY);
            Path2D tip = new Path2D.Double();
            tip.moveTo(x, tipY);
            tip.lineTo(x - 3, tipY - 5);
            tip.lineTo(x + 3, tipY - 5);
            tip.closePath();
            g.fill(tip);
        }

        private void centered(Graphics2D g, String text, double centerX, double baseline, Color color) {
            g.setColor(color);
            g.drawString(text, (float) (centerX - g.getFontMetrics().stringWidth(text) / 2.0), (float) baseline);
        }
    }

    private static final class CodePanel extends JPanel {
        private static final String[] LINES = {
            "if (lower >= upper) return;",
            "int mid = (lower + upper) / 2;",
            "recMergeSort(workSpace, lower, mid);",
            "recMergeSort(workSpace, mid + 1, upper);",
            "merge(workSpace, lower, mid + 1, upper);",
            "",
            "while (lowPtr <= leftEnd &&",
            "       highPtr <= upper) {",
            "  if (array[lowPtr] < array[highPtr])",
            "    workSpace[j++] = array[lowPtr++];",
            "  else",
            "    workSpace[j++] = array[highPtr++];",
            "}",
            "while (lowPtr <= leftEnd)",
            "  workSpace[j++] = array[lowPtr++];",
            "while (highPtr <= upper)",
            "  workSpace[j++] = array[highPtr++];",
            "for (j = 0; j < count; j++)",
            "  array[lower + j] = workSpace[j];"
        };
        private MergeSortStepper.Step current;

        CodePanel() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(325, 454));
            getAccessibleContext().setAccessibleName("Merge sort code with current lines highlighted");
        }
        void highlight(MergeSortStepper.Step step) { current = step; repaint(); }

        private boolean highlighted(int line) {
            if (current == null) return false;
            return switch (current.phase()) {
                case SPLIT -> line >= 1 && line <= 3;
                case COMPARE_COPY -> line == 6 || line == 7 || line == 8
                        || (current.sourceIndex() == current.leftIndex() ? line == 9 : line == 10 || line == 11);
                case REMAINING_COPY -> current.leftIndex() >= 0 ? line == 13 || line == 14 : line == 15 || line == 16;
                case COPY_BACK -> line == 17 || line == 18;
            };
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString("MERGE SORT CODE", 16, 28);
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            for (int i = 0; i < LINES.length; i++) {
                int baseline = 50 + i * 16;
                if (highlighted(i)) {
                    g.setColor(BLUE);
                    g.fillRoundRect(8, baseline - 12, getWidth() - 16, 16, 4, 4);
                    g.setColor(ACCENT);
                    g.fillRect(8, baseline - 12, 3, 16);
                }
                g.setColor(highlighted(i) ? TEXT : MUTED);
                g.drawString(LINES[i], 17, baseline);
            }
            g.dispose();
        }
    }
}
