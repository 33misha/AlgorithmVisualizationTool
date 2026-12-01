package avt;

/** A singly linked, double-ended list of long values. */
public class LinkedList {
    private static final class Link {
        final long dData;
        Link next;

        Link(long data) {
            dData = data;
        }
    }

    private Link first;
    private Link last;
    private int size;

    public boolean isEmpty() {
        return first == null;
    }

    public int size() {
        return size;
    }

    /** Inserts a value at the head of the list. */
    public void insertFirst(long value) {
        Link newLink = new Link(value);
        if (isEmpty()) {
            last = newLink;
        } else {
            newLink.next = first;
        }
        first = newLink;
        size++;
    }

    /** Inserts a value at the tail of the list. */
    public void insertLast(long value) {
        Link newLink = new Link(value);
        if (isEmpty()) {
            first = newLink;
        } else {
            last.next = newLink;
        }
        last = newLink;
        size++;
    }

    /** Removes and returns the head value. */
    public long deleteFirst() {
        if (isEmpty()) {
            throw new IllegalStateException("List is empty");
        }
        long removed = first.dData;
        first = first.next;
        size--;
        if (first == null) {
            last = null;
        }
        return removed;
    }

    /** Returns the value at a zero-based position. */
    public long valueAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("No list value at index " + index);
        }
        Link current = first;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.dData;
    }

    public void clear() {
        first = null;
        last = null;
        size = 0;
    }

    /** Prints the list from first to last. */
    public void displayList() {
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("List (first -> last):");
        System.out.print(" ");
        Link current = first;
        while (current != null) {
            System.out.print("[ " + current.dData + " ] -> ");
            current = current.next;
        }
        System.out.println("null");
        System.out.println("Items count: " + size);
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
}
