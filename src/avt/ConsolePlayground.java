package avt;
import java.util.Scanner;
public class ConsolePlayground {
    public static void main(String[] args) {
        start();
    }

    public static void start() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Console Playground!");
        breakLine();
        System.out.println("Choose an algorithim to visualize : \n " + "- - - - - - - - - - - - - - - - -\n" +
                           "[0] Bubble Sort \n" +
                           "[1] Selection Sort \n" +
                           "[2] Stack \n" +
                           "[3] Queue \n" +
                           "[4] Linked List \n" +
                           "[5] Merge Sort \n");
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
            default:
                System.out.println("Invalid Input");
                break;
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
        System.out.println("Press Enter to run merge sort: ");
        scanner.nextLine();
        System.out.println("Running merge sort. . .");
        mergeSort.mergeSort();
    }

    private static void linkedListPlayground(Scanner scanner) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'linkedListPlayground'");
    }

    private static void queuePlayGround(Scanner scanner) {
        System.out.println("\nO o . Queue Visualization . o O");
        System.out.println();
        int size = 5;
        Queue queue = new Queue(size);
        System.out.println("Insert Integers into Queue : ");
        System.out.println("| Queue Size: " + size);
        for(int i = 0 ; i < size; i++){
            System.out.print("| Enter value " + (i+1) + ": ");
            long value = scanner.nextLong();
            queue.insert(value);
        }
        scanner.nextLine();
        System.out.println();
        while(true){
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
            if(selection == 0){
                System.out.println("***Exiting Queue Visualization***");
                return;
            }
            switch(selection){
                case 1:
                    breakLine();
                    System.out.print("Enter value to insert: ");
                    long value = scanner.nextLong();
                    scanner.nextLine();
                    queue.insert(value);
                    System.out.println("Press Enter to continue: ");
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
                    System.out.println("Press Enter to continue: ");
                    scanner.nextLine();
                    break;
                default:
                    System.out.println("Invalid Choice");
                    break;
            }
        }
    }


    private static void selectionSortPlayground(Scanner scanner) {
        

    }
    private static void stackPlayground(Scanner scanner) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'stackPlayground'");
    }

    private static void bubbleSortPlayground(Scanner scanner) {
        System.out.println("O o . Bubble Sort Visualization . o O");
        System.out.println();
        int size = 10;
        BubbleSort array = new BubbleSort(size);
        System.out.println("Insert Integers into Array : ");
        System.out.println( "| Array Size: 10");
        for(int i = 0 ; i<size; i++){
            System.out.print("| Enter value " + (i+1) + ": ");
            long value = scanner.nextLong();
            array.insert(value);
            System.out.println();
        }
        scanner.nextLine();

        System.out.println("Press Enter to start bubble sort");
        scanner.nextLine();
        array.bubbleSort(scanner);
        System.out.println("    * * * Sorting Complete * * * ");
        array.display();
    }

    public static void breakLine(){
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
}
