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
        System.out.println("Choose alorithim to visualize : \n " + " - - - - - - - - - - - - \n" +
                           "[0] Bubble Sort \n" +
                           "[1] Selection Sort \n" +
                           "[2] Stack \n" +
                           "[3] Queue \n" +
                           "[4] Linked List \n" +
                           "[5] Merge Sort \n");
        System.out.print("Enter Choice Number: ");
        int input = scanner.nextInt();
        scanner.nextLine();
        
    }
    public static void breakLine(){
        System.out.println(" - - - - - - - - - - - - ");
    }
}
