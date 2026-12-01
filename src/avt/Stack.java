package avt;

/** A fixed-capacity, array-based stack of long values. */
public class Stack {
    private final int maxSize;
    private final long[] stackArray;
    private int top;

    public Stack(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Stack capacity must be positive");
        }
        maxSize = size;
        stackArray = new long[maxSize];
        top = -1;
    }

    public void push(long value) {
        if (isFull()) {
            throw new IllegalStateException("Stack is full");
        }
        stackArray[++top] = value;
    }

    public long pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }
        return stackArray[top--];
    }

    public long peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }
        return stackArray[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == maxSize - 1;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return maxSize;
    }

    /** Returns the value at a bottom-based stack index. */
    public long valueAt(int index) {
        if (index < 0 || index > top) {
            throw new IndexOutOfBoundsException("No stack value at index " + index);
        }
        return stackArray[index];
    }

    /** Prints values from the top of the stack down to the bottom. */
    public void display() {
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("Stack (top to bottom):");
        if (isEmpty()) {
            System.out.println(" [ -- ]  Stack is empty");
        }
        for (int i = top; i >= 0; i--) {
            System.out.println(" [ " + stackArray[i] + " ]" + (i == top ? " <- top" : ""));
        }
        System.out.println("Items count: " + size() + "/" + maxSize);
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
}
