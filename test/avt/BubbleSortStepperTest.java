package avt;

import java.util.Arrays;

/** Run with java -cp <compiled-test-directory> avt.BubbleSortStepperTest. */
public class BubbleSortStepperTest {
    private static int checkedArrays;

    public static void main(String[] args) {
        checkSort(new long[] {});
        checkSort(new long[] {7});
        checkSort(new long[] {2, 1});
        checkSort(new long[] {1, 2, 3, 4, 5});
        checkSort(new long[] {5, 4, 3, 2, 1});
        checkSort(new long[] {3, 1, 3, 2, 1});
        checkSort(new long[] {-4, 0, -9, 3, -4});
        checkSort(new long[] {Long.MAX_VALUE, 0, Long.MIN_VALUE});
        checkTransitions();
        checkEqualValues();
        checkResetAndCopies();
        for (int length = 0; length <= 6; length++) {
            checkAllArrays(new long[length], 0);
        }
        System.out.println("PASS: " + checkedArrays
                + " arrays, comparison counts, transitions, duplicates, reset, and defensive copies");
    }

    private static void checkSort(long[] input) {
        BubbleSortStepper sort = new BubbleSortStepper(input);
        long[] expected = input.clone();
        Arrays.sort(expected);
        int count = 0;
        while (!sort.isFinished()) {
            int in = sort.in();
            int out = sort.out();
            long[] before = sort.values();
            BubbleSortStepper.Step step = sort.next();
            check(step.left() == in && step.right() == in + 1 && step.out() == out,
                    "Step must report the compared indices");
            check(step.leftValue() == before[in] && step.rightValue() == before[in + 1],
                    "Step must preserve the pair before swapping");
            check(step.swapped() == (before[in] > before[in + 1]),
                    "Only strictly out-of-order neighbors should swap");
            check(step.passFinished() == (in + 1 == out), "Pass boundary mismatch");
            check(step.finished() == sort.isFinished(), "Finished state mismatch");
            check(sort.comparisonCount() == ++count, "Count must increase exactly once");
        }
        check(Arrays.equals(sort.values(), expected), "Incorrect sort: " + Arrays.toString(input));
        check(count == input.length * (input.length - 1) / 2,
                "Book's loops must make n(n-1)/2 comparisons, even for sorted input");
        try {
            sort.next();
            throw new AssertionError("Stepping after completion must fail");
        } catch (IllegalStateException expectedException) {
            // The view should disable Step once all comparisons are done.
        }
        checkedArrays++;
    }

    private static void checkTransitions() {
        BubbleSortStepper sort = new BubbleSortStepper(new long[] {3, 2, 1});
        check(sort.in() == 0 && sort.out() == 2, "Initial indices");
        BubbleSortStepper.Step first = sort.next();
        check(first.swapped() && !first.passFinished(), "First comparison");
        check(sort.in() == 1 && sort.out() == 2, "Advance in inside a pass");
        BubbleSortStepper.Step second = sort.next();
        check(second.passFinished() && !second.finished(), "First completed pass");
        check(sort.in() == 0 && sort.out() == 1, "Reset in and shrink out");
        BubbleSortStepper.Step third = sort.next();
        check(third.left() == 0 && third.right() == 1 && third.out() == 1,
                "Final two-element comparison must not be skipped");
        check(third.passFinished() && third.finished(), "Final pass must finish");
        check(sort.out() == 0, "Completed out");
    }

    private static void checkEqualValues() {
        BubbleSortStepper sort = new BubbleSortStepper(new long[] {4, 4, 4});
        while (!sort.isFinished()) {
            check(!sort.next().swapped(), "Equal values must retain their order");
        }
        check(sort.comparisonCount() == 3, "Equal values still require comparisons");
    }

    private static void checkResetAndCopies() {
        long[] original = {2, 1};
        BubbleSortStepper sort = new BubbleSortStepper(original);
        original[0] = 99;
        long[] snapshot = sort.values();
        snapshot[0] = 100;
        check(sort.values()[0] == 2, "Constructor and snapshots must copy data");
        sort.next();
        long[] replacement = {7, -1, 0};
        sort.reset(replacement);
        replacement[0] = 55;
        check(sort.values()[0] == 7, "Reset must copy its input");
        check(sort.comparisonCount() == 0 && sort.in() == 0 && sort.out() == 2,
                "Reset must restore indices and count");
        sort.reset(new long[0]);
        check(sort.isFinished() && sort.out() == -1, "Empty reset is already finished");
        sort.reset(new long[] {8});
        check(sort.isFinished() && sort.out() == 0, "Single-item reset is already finished");
    }

    private static void checkAllArrays(long[] values, int index) {
        if (index == values.length) {
            checkSort(values);
            return;
        }
        for (long value = -1; value <= 1; value++) {
            values[index] = value;
            checkAllArrays(values, index + 1);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
