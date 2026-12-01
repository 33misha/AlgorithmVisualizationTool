package avt;

import java.util.Scanner;

/** Selection sort implementation from the Lafore array example. */
public class SelectionSort {
    static class ArraySel {
        private final long[] values;
        private int size;

        ArraySel(int capacity) {
            values = new long[capacity];
        }

        void insert(long value) {
            values[size++] = value;
        }

        void display() {
            System.out.println("- - - - - - - - - - - - - - - - -");
            for (int i = 0; i < size; i++) {
                System.out.print(" [" + values[i] + "] ");
            }
            System.out.println();
            for (int i = 0; i < size; i++) {
                System.out.print(" [ " + i + " ] ");
            }
            System.out.println();
            System.out.println("- - - - - - - - - - - - - - - - -");
        }

        void selectionSort() {
            for (int out = 0; out < size - 1; out++) {
                int min = out;
                for (int in = out + 1; in < size; in++) {
                    if (values[in] < values[min]) {
                        min = in;
                    }
                }
                swap(out, min);
            }
        }

        void selectionSort(Scanner scanner) {
            System.out.println("Running Selection Sort...");
            for (int out = 0; out < size - 1; out++) {
                int min = out;
                for (int in = out + 1; in < size; in++) {
                    System.out.println("Current indexes: out = " + out + " in = " + in + " min = " + min);
                    display();
                    System.out.println("Comparing " + values[in] + " with minimum " + values[min] + ".");
                    if (values[in] < values[min]) {
                        min = in;
                        System.out.println("New minimum at index " + min + ".");
                    } else {
                        System.out.println("Minimum stays at index " + min + ".");
                    }
                    System.out.println("Press Enter to continue.");
                    scanner.nextLine();
                    System.out.println();
                }
                if (min != out) {
                    System.out.println("Swapping " + values[out] + " and " + values[min] + ".");
                } else {
                    System.out.println("Index " + out + " already contains the minimum.");
                }
                swap(out, min);
                System.out.println("  * * * New Array * * * ");
                display();
                System.out.println("Press Enter to continue.");
                scanner.nextLine();
                System.out.println();
            }
        }

        private void swap(int first, int second) {
            long temp = values[first];
            values[first] = values[second];
            values[second] = temp;
        }
    }
}
