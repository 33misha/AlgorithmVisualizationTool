package avt;
import java.util.Scanner;
public class ConsolePlayground {
    public static void main(String[] args) {
        start();
    }

    public static void start() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Console Playground!");
        while (true) {
            breakLine();
            System.out.println("Choose an algorithm to visualize:\n" + "- - - - - - - - - - - - - - - - -\n" +
                               "[0] Bubble Sort \n" +
                               "[1] Selection Sort \n" +
                               "[2] Stack \n" +
                               "[3] Queue \n" +
                               "[4] Linked List \n" +
                               "[5] Merge Sort \n" +
                               "[6] Exit \n");
            System.out.print("Enter Choice Number: ");
            int input = scanner.nextInt();
            scanner.nextLine();
            breakLine();
            switch(input){
                case 0:
                    bubbleSortPlayground(scanner);
                    break;
                case 1:
                    selectionSortPlayground(scanner);
                    break;
                case 2:
                    stackPlayground(scanner);
                    break;
                case 3:
                    queuePlayGround(scanner);
                    break;
                case 4:
                    linkedListPlayground(scanner);
                    break;
                case 5:
                    mergeSortPlayground(scanner);
                    break;
                case 6:
                    System.out.println("Exiting Console Playground.");
                    return;
                default:
                    System.out.println("Invalid Input");
                    break;
            }
        }
    }
    private static void mergeSortPlayground(Scanner scanner) {
        System.out.println("\n O o . Merge Sort Visualization . o O");
        System.out.println();
        int size = 10;
        MergeSort mergeSort = new MergeSort(size);
        System.out.println("Inserting 10 example integers...");
        mergeSort.insert(12);
        mergeSort.insert(27);
        mergeSort.insert(23);
        mergeSort.insert(92);
        mergeSort.insert(65);
        mergeSort.insert(22);
        mergeSort.insert(34);
        mergeSort.insert(19);
        mergeSort.insert(29);
        mergeSort.insert(99);
        mergeSort.display();
        System.out.println("Press Enter to run Merge Sort.");
        scanner.nextLine();
        System.out.println();
        System.out.println("Running Merge Sort...");
        mergeSort.mergeSort(scanner);
    }

    private static void linkedListPlayground(Scanner scanner) {
        LinkedList list = new LinkedList();
        System.out.println("\nO o . Linked List Visualization . o O");
        System.out.println();
        while (true) {
            breakLine();
            System.out.println(" * * * Choose Linked List Operation * * * ");
            System.out.println("[1] Insert first\n[2] Insert last\n[3] Delete first\n[4] Display\n[0] Back to main menu");
            System.out.print("Enter choice: ");
            int selection = scanner.nextInt();
            scanner.nextLine();
            System.out.println();
            switch (selection) {
                case 1:
                case 2:
                    System.out.print("Enter value to insert: ");
                    long value = scanner.nextLong();
                    scanner.nextLine();
                    if (selection == 1) {
                        list.insertFirst(value);
                        System.out.println("Inserted " + value + " at the first node.");
                    } else {
                        list.insertLast(value);
                        System.out.println("Inserted " + value + " at the last node.");
                    }
                    list.displayList();
                    break;
                case 3:
                    if (list.isEmpty()) {
                        System.out.println("Delete failed - list is empty.");
                    } else {
                        System.out.println("Deleted " + list.deleteFirst() + " from the first node.");
                        list.displayList();
                    }
                    break;
                case 4:
                    list.displayList();
                    break;
                case 0:
                    System.out.println("Returning to the main menu.\n");
                    return;
                default:
                    System.out.println("Invalid Choice");
                    break;
            }
            System.out.println();
        }
    }

    private static void queuePlayGround(Scanner scanner) {
        System.out.println("\nO o . Queue Visualization . o O");
        System.out.println();
        int size = 5;
        Queue queue = new Queue(size);
        System.out.println("Insert integers into Queue:");
        System.out.println("| Queue Capacity: " + size);
        for(int i = 0 ; i < size; i++){
            System.out.print("| Enter value " + (i+1) + ": ");
            long value = scanner.nextLong();
            queue.insert(value);
        }
        scanner.nextLine();
        System.out.println();
        while(true){
            breakLine();
            System.out.println("* * * Choose Queue Operation * * *");
            System.out.print("[1] Insert a value\n" + 
                            "[2] Remove the front value\n" + 
                            "[3] Peek at the Front\n" + 
                            "[4] Display the Queue\n" + 
                            "[0] Exit\n");
            System.out.print("Enter choice: ");
            int selection;
            selection = scanner.nextInt();
            scanner.nextLine();
            System.out.println();
            if(selection == 0){
                System.out.println("Returning to the main menu.\n");
                return;
            }
            switch(selection){
                case 1:
                    breakLine();
                    System.out.print("Enter value to insert: ");
                    long value = scanner.nextLong();
                    scanner.nextLine();
                    queue.insert(value);
                    System.out.println("Press Enter to continue.");
                    scanner.nextLine();
                    break;
                case 2:
                    breakLine();
                    System.out.println("Removing Front Value -");
                    queue.remove(scanner);
                    break;
                case 3:
                    breakLine();
                    System.out.println("Now peeking at the front value: ");
                    queue.peekFront(scanner);
                    break;
                case 4: 
                    breakLine();
                    System.out.println("Displaying Queue");
                    queue.displayQueue();
                    System.out.println("Press Enter to continue.");
                    scanner.nextLine();
                    break;
                default:
                    System.out.println("Invalid Choice");
                    break;
            }
            System.out.println();
        }
    }


    private static void selectionSortPlayground(Scanner scanner) {
        System.out.println("\nO o . Selection Sort Visualization . o O");
        System.out.println();
        int size = 10;
        SelectionSort.ArraySel array = new SelectionSort.ArraySel(size);
        System.out.println("Insert integers into array:");
        System.out.println("| Array Size: " + size);
        for (int i = 0; i < size; i++) {
            System.out.print("| Enter value " + (i + 1) + ": ");
            array.insert(scanner.nextLong());
        }
        scanner.nextLine();
        System.out.println();
        System.out.println("Starting array:");
        array.display();
        System.out.println("Press Enter to start selection sort.");
        scanner.nextLine();
        System.out.println();
        array.selectionSort(scanner);
        System.out.println(" * * * Sorting Complete * * * ");
        array.display();
    }
    private static void stackPlayground(Scanner scanner) {
        Stack stack = new Stack(5);
        System.out.println("\nO o . Stack Visualization . o O");
        System.out.println("| Stack Capacity: " + stack.capacity());
        System.out.println();
        while (true) {
            breakLine();
            System.out.println(" * * * Choose Stack Operation * * * ");
            System.out.println("[1] Push a value\n[2] Pop the top value\n[3] Peek at the top\n[4] Display\n[0] Back to main menu");
            System.out.print("Enter choice: ");
            int selection = scanner.nextInt();
            scanner.nextLine();
            System.out.println();
            switch (selection) {
                case 1:
                    if (stack.isFull()) {
                        System.out.println("Push failed - stack is full.");
                    } else {
                        System.out.print("Enter value to push: ");
                        long value = scanner.nextLong();
                        scanner.nextLine();
                        stack.push(value);
                        System.out.println("Pushed " + value + ".");
                        stack.display();
                    }
                    break;
                case 2:
                    if (stack.isEmpty()) {
                        System.out.println("Pop failed - stack is empty.");
                    } else {
                        System.out.println("Popped " + stack.pop() + ".");
                        stack.display();
                    }
                    break;
                case 3:
                    if (stack.isEmpty()) {
                        System.out.println("Peek failed - stack is empty.");
                    } else {
                        System.out.println("Top value: " + stack.peek());
                    }
                    break;
                case 4:
                    stack.display();
                    break;
                case 0:
                    System.out.println("Returning to the main menu.\n");
                    return;
                default:
                    System.out.println("Invalid Choice");
                    break;
            }
            System.out.println();
        }
    }

    private static void bubbleSortPlayground(Scanner scanner) {
        System.out.println("\nO o . Bubble Sort Visualization . o O");
        System.out.println();
        int size = 10;
        BubbleSort array = new BubbleSort(size);
        System.out.println("Insert integers into array:");
        System.out.println( "| Array Size: 10");
        for(int i = 0 ; i<size; i++){
            System.out.print("| Enter value " + (i+1) + ": ");
            long value = scanner.nextLong();
            array.insert(value);
            System.out.println();
        }
        scanner.nextLine();

        System.out.println("Press Enter to start Bubble Sort.");
        scanner.nextLine();
        System.out.println();
        array.bubbleSort(scanner);
        System.out.println("    * * * Sorting Complete * * * ");
        array.display();
    }

    public static void breakLine(){
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
}
