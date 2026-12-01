package avt;
import java.util.Scanner;

public class Queue {
    private int maxSize;
    private long[] queArray;
    private int front;
    private int rear;
    private int nItems;

    public Queue(int size){
        maxSize = size;
        queArray = new long[maxSize];
        front = 0;
        rear = -1;
        nItems = 0;
    }
    public void insert(long num){
        if(isFull()){
            System.out.println("Insertion Failed - Queue Full");
            displayQueue();
            return;
        }
        if(rear == maxSize-1) {
            rear = -1;
        }
        queArray[++rear] = num;
        nItems++;
        System.out.println("Inserted " + num + " at index " + rear + ".");
        displayQueue();
    }
    public long remove(Scanner scanner){
        if(isEmpty()){
            System.out.println("Removal Failed - Queue Empty");
            return 0;
        }
        long temp = queArray[front++]; 
        if(front == maxSize){
            front = 0;
        }
        nItems--;
        System.out.println("Removed " + temp + ".");
        displayQueue();
        System.out.println("Press Enter to continue.");
        scanner.nextLine();
        return temp;
    }
    public void peekFront(Scanner scanner){
        if(isEmpty()){
            System.out.println("Peek Failed - Queue Empty");
            return;
        }
        System.out.println("Front value: " + queArray[front]);
        System.out.println("Press Enter to continue.");
        scanner.nextLine();
    }
    public boolean isEmpty(){
        return (nItems == 0);
    }
    public boolean isFull(){
        return (nItems == maxSize);
    }
    public int size(){
        return nItems;
    }
    public void breakLine(){
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
    public void displayQueue(){
        breakLine();
        System.out.print("Values: ");
        for(int i = 0; i<maxSize; i++){
            boolean occupied = ((i - front + maxSize) % maxSize) < nItems;
            if(occupied){   
                System.out.print(" [ " + queArray[i] + " ] ");
            } else System.out.print(" [ -- ] ");
        }
        System.out.println();
        System.out.print("Index:  ");
        for(int i = 0; i<maxSize; i++){
            System.out.print(" [ " + i + "  ] ");
        }
        System.out.println();
        System.out.println("Front index: " + front);
        System.out.println("Rear index: " + rear);
        System.out.println("Items count: " + nItems + "/" + maxSize);
        breakLine();
        
    }

}
