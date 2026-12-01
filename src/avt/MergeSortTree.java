package avt;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Set;
import javax.swing.JPanel;

/** Displays the recursive ranges, including splits that have yet to occur. */
final class MergeSortTree extends JPanel {
    private static final Color PANEL = new Color(29, 38, 56);
    private static final Color BACKGROUND = new Color(18, 24, 38);
    private static final Color BLUE = new Color(0x002080);
    private static final Color TEAL = new Color(75, 219, 190);
    private static final Color TEXT = new Color(238, 243, 250);
    private static final Color MUTED = new Color(166, 180, 198);
    private static final Color BORDER = new Color(55, 69, 91);
    private static final Color MERGED = new Color(36, 76, 78);
    private static final int NODE_WIDTH = 48;
    private static final int NODE_HEIGHT = 18;
    private static final int ROW_HEIGHT = 25;
    private static final int TOP = 45;
    private static final int MARGIN = 30;

    private int count;
    private int activeLower = -1;
    private int activeUpper = -1;
    private Set<String> splitRanges = Set.of();
    private Set<String> mergedRanges = Set.of();

    MergeSortTree() {
        setOpaque(true);
        setBackground(PANEL);
        setPreferredSize(new Dimension(360, 150));
        getAccessibleContext().setAccessibleName("Merge sort split tree");
    }

    /** Range keys are encoded as lower:upper; supplied sets are defensively copied. */
    void updateTree(int count, int activeLower, int activeUpper,
                    Set<String> splitRanges, Set<String> mergedRanges) {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative.");
        }
        this.count = count;
        this.activeLower = activeLower;
        this.activeUpper = activeUpper;
        this.splitRanges = Set.copyOf(splitRanges);
        this.mergedRanges = Set.copyOf(mergedRanges);
        getAccessibleContext().setAccessibleDescription(count + " values; current range "
                + (activeLower < 0 ? "none" : activeLower + " through " + activeUpper)
                + "; " + this.splitRanges.size() + " splits and "
                + this.mergedRanges.size() + " merged sections.");
        int levels = count <= 1 ? 1 : 1 + (int) Math.ceil(Math.log(count) / Math.log(2));
        setPreferredSize(new Dimension(Math.max(360, MARGIN * 2 + count * 48),
                TOP + (levels - 1) * ROW_HEIGHT + NODE_HEIGHT / 2 + 10));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.setColor(MUTED);
        g.drawString("SPLIT TREE", 16, 22);
        drawLegend(g);
        if (count == 0) {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.setColor(MUTED);
            g.drawString("No values to split.", 16, TOP + 8);
        } else {
            Node root = build(0, count - 1, 0);
            drawEdges(g, root);
            drawNodes(g, root);
        }
        g.dispose();
    }

    private void drawLegend(Graphics2D g) {
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        int x = 125;
        x = legendItem(g, x, BLUE, TEAL, "Current");
        x = legendItem(g, x, new Color(27, 47, 94), BORDER, "Split");
        x = legendItem(g, x, MERGED, TEAL, "Merged");
        legendItem(g, x, BACKGROUND, BORDER, "Upcoming");
    }

    private int legendItem(Graphics2D g, int x, Color fill, Color stroke, String text) {
        g.setColor(fill);
        g.fillRoundRect(x, 10, 11, 11, 3, 3);
        g.setColor(stroke);
        g.drawRoundRect(x, 10, 11, 11, 3, 3);
        g.setColor(MUTED);
        g.drawString(text, x + 16, 20);
        return x + 25 + g.getFontMetrics().stringWidth(text);
    }

    private Node build(int lower, int upper, int depth) {
        Node node = new Node(lower, upper, depth);
        if (lower < upper) {
            int mid = lower + (upper - lower) / 2;
            node.left = build(lower, mid, depth + 1);
            node.right = build(mid + 1, upper, depth + 1);
            node.x = (node.left.x + node.right.x) / 2;
        } else {
            double available = Math.max(0, getWidth() - 2.0 * MARGIN);
            node.x = count == 1 ? getWidth() / 2.0 : MARGIN + lower * available / (count - 1);
        }
        node.y = TOP + depth * ROW_HEIGHT;
        return node;
    }

    private void drawEdges(Graphics2D g, Node node) {
        if (node.left == null) return;
        g.setColor(BORDER);
        g.setStroke(new BasicStroke(1f));
        g.drawLine((int) node.x, (int) (node.y + NODE_HEIGHT / 2),
                (int) node.left.x, (int) (node.left.y - NODE_HEIGHT / 2));
        g.drawLine((int) node.x, (int) (node.y + NODE_HEIGHT / 2),
                (int) node.right.x, (int) (node.right.y - NODE_HEIGHT / 2));
        drawEdges(g, node.left);
        drawEdges(g, node.right);
    }

    private void drawNodes(Graphics2D g, Node node) {
        String key = node.lower + ":" + node.upper;
        boolean active = node.lower == activeLower && node.upper == activeUpper;
        boolean merged = mergedRanges.contains(key);
        boolean split = splitRanges.contains(key);
        Color fill = active ? BLUE : merged ? MERGED : split ? new Color(27, 47, 94) : BACKGROUND;
        Color outline = active || merged ? TEAL : BORDER;
        RoundRectangle2D shape = new RoundRectangle2D.Double(node.x - NODE_WIDTH / 2.0,
                node.y - NODE_HEIGHT / 2.0, NODE_WIDTH, NODE_HEIGHT, 8, 8);
        g.setColor(fill);
        g.fill(shape);
        g.setColor(outline);
        g.setStroke(new BasicStroke(active ? 2f : 1f));
        g.draw(shape);
        String text = "[" + node.lower + "]-[" + node.upper + "]";
        g.setFont(new Font(Font.MONOSPACED, active ? Font.BOLD : Font.PLAIN, 11));
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(active || merged || split ? TEXT : MUTED);
        g.drawString(text, (float) (node.x - metrics.stringWidth(text) / 2.0),
                (float) (node.y + (metrics.getAscent() - metrics.getDescent()) / 2.0));
        if (node.left != null) {
            drawNodes(g, node.left);
            drawNodes(g, node.right);
        }
    }

    private static final class Node {
        final int lower;
        final int upper;
        final int depth;
        double x;
        double y;
        Node left;
        Node right;

        Node(int lower, int upper, int depth) {
            this.lower = lower;
            this.upper = upper;
            this.depth = depth;
        }
    }
}
