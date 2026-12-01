package avt;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** A nonblocking, one-action-at-a-time version of the textbook merge sort. */
final class MergeSortStepper {
    enum Phase { SPLIT, COMPARE_COPY, REMAINING_COPY, COPY_BACK }

    /** Ranges are inclusive. Hidden nodes still describe the complete split tree. */
    record Node(int lower, int upper, int depth, boolean revealed, boolean split, boolean merged) { }

    /**
     * Pointer and source indices are from immediately before this step. An index
     * is -1 when it is not applicable or the corresponding half is exhausted.
     * A copy-back writes the entire workspace section, not a single position.
     */
    record Step(Phase phase, int lower, int mid, int upper, int leftIndex,
                int rightIndex, int sourceIndex, int workspaceIndex, long value,
                boolean finished, String message) { }

    private static final class TreeNode {
        final int lower;
        final int upper;
        final int depth;
        TreeNode left;
        TreeNode right;
        boolean revealed;
        boolean split;
        boolean merged;

        TreeNode(int lower, int upper, int depth) {
            this.lower = lower;
            this.upper = upper;
            this.depth = depth;
        }
    }

    private static final class Task {
        final TreeNode node;
        final boolean merge;
        boolean started;
        int left;
        int right;
        int used;

        Task(TreeNode node, boolean merge) {
            this.node = node;
            this.merge = merge;
        }
    }

    private long[] values;
    private long[] workspace;
    private int workspaceSize;
    private int workspaceLower;
    private int workspaceUpper;
    private int comparisons;
    private final List<TreeNode> tree = new ArrayList<>();
    private final Deque<Task> tasks = new ArrayDeque<>();

    MergeSortStepper(long[] values) {
        reset(values);
    }

    void reset(long[] initialValues) {
        Objects.requireNonNull(initialValues, "values");
        values = initialValues.clone();
        workspace = new long[values.length];
        workspaceSize = 0;
        workspaceLower = -1;
        workspaceUpper = -1;
        comparisons = 0;
        tree.clear();
        tasks.clear();
        if (values.length > 0) {
            TreeNode root = buildTree(0, values.length - 1, 0);
            root.revealed = true;
            if (root.lower == root.upper) {
                root.merged = true;
            } else {
                tasks.push(new Task(root, false));
            }
        }
    }

    private TreeNode buildTree(int lower, int upper, int depth) {
        TreeNode node = new TreeNode(lower, upper, depth);
        tree.add(node);
        if (lower < upper) {
            int mid = lower + (upper - lower) / 2;
            node.left = buildTree(lower, mid, depth + 1);
            node.right = buildTree(mid + 1, upper, depth + 1);
        }
        return node;
    }

    boolean isFinished() { return tasks.isEmpty(); }
    int comparisonCount() { return comparisons; }
    long[] values() { return values.clone(); }
    long[] workspace() { return workspace.clone(); }
    int workspaceSize() { return workspaceSize; }
    int workspaceLower() { return workspaceLower; }
    int workspaceUpper() { return workspaceUpper; }

    List<Node> nodes() {
        List<Node> result = new ArrayList<>(tree.size());
        for (TreeNode node : tree) {
            result.add(new Node(node.lower, node.upper, node.depth,
                    node.revealed, node.split, node.merged));
        }
        return List.copyOf(result);
    }

    Step next() {
        if (isFinished()) {
            throw new IllegalStateException("Merge Sort has no remaining steps.");
        }
        while (true) {
            Task task = tasks.peek();
            TreeNode node = task.node;
            int lower = node.lower;
            int upper = node.upper;
            int mid = lower + (upper - lower) / 2;

            if (!task.merge) {
                tasks.pop();
                node.split = true;
                node.left.revealed = true;
                node.right.revealed = true;
                node.left.merged = node.left.lower == node.left.upper;
                node.right.merged = node.right.lower == node.right.upper;
                tasks.push(new Task(node, true));
                if (node.right.lower < node.right.upper) tasks.push(new Task(node.right, false));
                if (node.left.lower < node.left.upper) tasks.push(new Task(node.left, false));
                return new Step(Phase.SPLIT, lower, mid, upper, -1, -1, -1, -1, 0,
                        false, "Section indices split [" + lower + "] - [" + upper + "]. "
                                + "Left section [" + lower + "] - [" + mid + "]; "
                                + "right section [" + (mid + 1) + "] - [" + upper + "].");
            }

            if (!task.started) {
                task.started = true;
                task.left = lower;
                task.right = mid + 1;
                task.used = 0;
                workspaceSize = 0;
                workspaceLower = lower;
                workspaceUpper = upper;
            }
            int leftIndex = task.left <= mid ? task.left : -1;
            int rightIndex = task.right <= upper ? task.right : -1;
            if (leftIndex >= 0 && rightIndex >= 0) {
                long left = values[leftIndex];
                long right = values[rightIndex];
                comparisons++;
                // Match the book and console version: equality takes the right value.
                int source = left < right ? task.left++ : task.right++;
                int target = task.used++;
                long value = values[source];
                workspace[target] = value;
                workspaceSize = task.used;
                return new Step(Phase.COMPARE_COPY, lower, mid, upper, leftIndex,
                        rightIndex, source, target, value, false,
                        "Comparing " + left + " and " + right + ". Copying " + value
                                + " to workspace index [" + target + "].");
            }
            if (leftIndex >= 0 || rightIndex >= 0) {
                boolean fromLeft = leftIndex >= 0;
                int source = fromLeft ? task.left++ : task.right++;
                int target = task.used++;
                long value = values[source];
                workspace[target] = value;
                workspaceSize = task.used;
                return new Step(Phase.REMAINING_COPY, lower, mid, upper, leftIndex,
                        rightIndex, source, target, value, false,
                        "Copying remaining " + (fromLeft ? "left" : "right") + " value " + value
                                + " to workspace index [" + target + "].");
            }

            for (int i = 0; i < task.used; i++) {
                values[lower + i] = workspace[i];
            }
            node.merged = true;
            tasks.pop();
            boolean finished = tasks.isEmpty();
            return new Step(Phase.COPY_BACK, lower, mid, upper, -1, -1, -1, -1, 0,
                    finished, "Copying workspace back to array indices ["
                            + lower + "] - [" + upper + "].");
        }
    }
}
