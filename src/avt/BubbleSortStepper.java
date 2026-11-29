package avt;

/** The book's bubble sort loops, paused after each neighboring comparison. */
final class BubbleSortStepper {
    private long[] values;
    private int in;
    private int out;
    private int comparisons;

    BubbleSortStepper(long[] values) {
        reset(values);
    }

    void reset(long[] values) {
        this.values = values.clone();
        in = 0;
        out = values.length - 1;
        comparisons = 0;
    }

    long[] values() {
        return values.clone();
    }

    int comparisonCount() {
        return comparisons;
    }

    /** Index of the next pair's left value; inactive once finished. */
    int in() {
        return in;
    }

    /** Last unsorted index; zero when finished, or -1 for an empty array. */
    int out() {
        return out;
    }

    boolean isFinished() {
        return out <= 0;
    }

    Step next() {
        if (isFinished()) {
            throw new IllegalStateException("There are no comparisons left.");
        }

        int left = in;
        int right = in + 1;
        int currentOut = out;
        long leftValue = values[left];
        long rightValue = values[right];
        boolean swapped = leftValue > rightValue;
        if (swapped) {
            values[left] = rightValue;
            values[right] = leftValue;
        }
        comparisons++;

        in++;
        boolean passFinished = in == out;
        if (passFinished) {
            in = 0;
            out--;
        }

        return new Step(left, right, currentOut, leftValue, rightValue,
                swapped, passFinished, isFinished());
    }

    /** Pair values and indices describe the comparison before its optional swap. */
    record Step(int left, int right, int out, long leftValue, long rightValue,
            boolean swapped, boolean passFinished, boolean finished) {
    }
}
