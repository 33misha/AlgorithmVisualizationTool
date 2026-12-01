package avt;

import java.util.Arrays;
import java.util.Objects;

/** Circular-array queue operations, presented as nonblocking steps. */
final class QueueStepper {
    enum Operation { INSERT, REMOVE, PEEK }
    enum Phase { CHECK, WRAP, APPLY }

    /**
     * CHECK verifies capacity/contents, WRAP previews a pointer returning to zero,
     * and APPLY completes a successful operation. Failed CHECK steps are complete;
     * every other step is successful. -1 means there is no applicable slot.
     * WRAP's fromIndex and toIndex describe the pointer's movement. On APPLY,
     * fromIndex is the removed/peeked slot (or -1 for an insertion); toIndex is
     * the insertion/peek slot (or the new front for a removal).
     */
    record Step(Operation operation, Phase phase, boolean success, boolean complete,
                int fromIndex, int toIndex, long value, String message) { }

    private final long[] values;
    private int front;
    private int rear;
    private int size;
    private Operation operation;
    private Phase phase;
    private long insertedValue;

    QueueStepper(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive.");
        }
        values = new long[capacity];
        reset();
    }

    void reset() {
        Arrays.fill(values, 0);
        front = 0;
        rear = -1;
        size = 0;
        operation = null;
        phase = null;
    }

    /** Set a preset's FIFO contents into slots beginning at a physical index. */
    void load(long[] initialValues, int frontIndex) {
        Objects.requireNonNull(initialValues, "initialValues");
        if (initialValues.length > capacity() || frontIndex < 0 || frontIndex >= capacity()) {
            throw new IllegalArgumentException("Preset exceeds the queue or has an invalid front index.");
        }
        reset();
        if (initialValues.length == 0) {
            return;
        }
        front = frontIndex;
        size = initialValues.length;
        for (int i = 0; i < size; i++) {
            values[(front + i) % capacity()] = initialValues[i];
        }
        rear = (front + size - 1) % capacity();
    }

    int capacity() { return values.length; }
    int front() { return front; }
    int rear() { return rear; }
    int size() { return size; }
    boolean isEmpty() { return size == 0; }
    boolean isFull() { return size == capacity(); }
    boolean isBusy() { return operation != null; }
    long[] values() { return values.clone(); }

    boolean occupied(int index) {
        Objects.checkIndex(index, capacity());
        return (index - front + capacity()) % capacity() < size;
    }

    void begin(Operation operation, long value) {
        Objects.requireNonNull(operation, "operation");
        if (isBusy()) {
            throw new IllegalStateException("Finish the current operation first.");
        }
        this.operation = operation;
        insertedValue = value;
        phase = Phase.CHECK;
    }

    Step next() {
        if (!isBusy()) {
            throw new IllegalStateException("Choose an operation first.");
        }
        Operation action = operation;
        if (phase == Phase.CHECK) {
            boolean blocked = action == Operation.INSERT ? isFull() : isEmpty();
            if (blocked) {
                operation = null;
                phase = null;
                String message = action == Operation.INSERT
                        ? "Queue is full; insert is unavailable."
                        : "Queue is empty; " + action.name().toLowerCase() + " is unavailable.";
                return new Step(action, Phase.CHECK, false, true, -1, -1, 0, message);
            }
            long value = action == Operation.INSERT ? insertedValue : values[front];
            int index = action == Operation.INSERT ? (rear + 1) % capacity() : front;
            boolean wraps = action == Operation.INSERT ? rear == capacity() - 1
                    : action == Operation.REMOVE && front == capacity() - 1;
            phase = wraps ? Phase.WRAP : Phase.APPLY;
            String message = action == Operation.INSERT
                    ? "Space is available; insert " + value + "."
                    : "Queue has items; " + action.name().toLowerCase() + " the front value " + value + ".";
            return new Step(action, Phase.CHECK, true, false, index, index, value, message);
        }
        if (phase == Phase.WRAP) {
            phase = Phase.APPLY;
            boolean insert = action == Operation.INSERT;
            long value = insert ? insertedValue : values[front];
            return new Step(action, Phase.WRAP, true, false, capacity() - 1, 0, value,
                    (insert ? "Rear" : "Front") + " wraps from index " + (capacity() - 1) + " to 0.");
        }

        int from;
        int to;
        long value;
        String message;
        if (action == Operation.INSERT) {
            rear = (rear + 1) % capacity();
            values[rear] = insertedValue;
            size++;
            from = -1;
            to = rear;
            value = insertedValue;
            message = "Inserted " + value + " at index " + rear + ".";
        } else if (action == Operation.REMOVE) {
            from = front;
            value = values[front];
            front = (front + 1) % capacity();
            size--;
            to = front;
            message = "Removed " + value + " from index " + from + ".";
        } else {
            from = front;
            to = front;
            value = values[front];
            message = "Front value is " + value + "; the queue is unchanged.";
        }
        operation = null;
        phase = null;
        return new Step(action, Phase.APPLY, true, true, from, to, value, message);
    }
}
