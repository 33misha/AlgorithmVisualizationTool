package avt;
import java.util.Scanner;
public class MergeSort {
    private long[] array;
    private int nElements;

    public MergeSort(int max){
        array = new long[max];
        nElements = 0;
    }
    public void insert(long value){
        if(nElements<array.length){
            array[nElements] = value;
            nElements++;
        }
        else{
            System.out.println("Array Full - Insertion Failed");
        }

    }
    public void display(){
        breakLine();
        for(int i = 0; i<nElements; i++){
            System.out.print(" [ " + array[i] + " ] ");
        }
        System.out.println();
        breakLine();
    }
    public void breakLine(){
        System.out.println("- - - - - - - - - - - - - - - - -");
    }
    public void mergeSort(Scanner scanner){
        long[] workSpace = new long[nElements];
        recMergeSort(workSpace, 0, nElements -1, scanner);
        System.out.println("Merge Sort Complete");
    }
    private void recMergeSort(long[] workSpace, int lower, int upper, Scanner scanner) {
        if(lower >= upper) return;
        int mid = (upper+lower)/2;

        breakLine();
        System.out.println(" * * * SPLIT * * *");
        displaySection("Section indices split", lower, upper);
        displaySection("Left section", lower, mid);
        displaySection("Right section", mid+1, upper);
        System.out.println();
        System.out.println("Press Enter to continue.");
        scanner.nextLine();
        System.out.println();

        recMergeSort(workSpace, lower, mid, scanner);
        recMergeSort(workSpace, mid+1, upper, scanner);

        breakLine();
        System.out.println(" * * * MERGE * * *");
        displaySection("Left sorted section", lower, mid);
        displaySection("Right sorted section", mid+1, upper);
        System.out.println();

        merge(workSpace, lower, mid+1, upper);

        System.out.println();
        displaySection("Merged section", lower, upper);
        System.out.println("Press Enter to continue.");
        scanner.nextLine();
        System.out.println();
    }
    private void displaySection(String label, int lower, int upper){
        System.out.print(label + " [" + lower + "] - [" + upper + "]:");
        for(int i = lower; i <= upper; i++){
            System.out.print(" [" + array[i] + "]");
        }
        System.out.println();
    }
    private void merge(long[] workSpace, int lower, int mid, int upper){
        int lowPtr = lower;
        int highPtr = mid;
        int leftEnd = mid - 1;
        int j = 0;
        int count = upper - lower + 1;
        while(lowPtr <= leftEnd && highPtr <= upper){
            System.out.println("Comparing " + array[lowPtr] + " and " + array[highPtr]);
            if( array[lowPtr] < array[highPtr] ){
                System.out.println("Copying " + array[lowPtr] + " to workspace index " + j);
                workSpace[j++] = array[lowPtr++];
            }
            else{
                System.out.println("Copying " + array[highPtr] + " to workspace index " + j);
                workSpace[j++] = array[highPtr++];
            }
        }
        while(lowPtr <= leftEnd){
            System.out.println("Copying remaining left value " + array[lowPtr]);
            workSpace[j++] = array[lowPtr++];
        }
        while(highPtr <= upper){
            System.out.println("Copying remaining right value " + array[highPtr]);
            workSpace[j++] = array[highPtr++];
        }
        System.out.println("Copying workspace back to array indices [ "+ lower + " ] to [ " + upper + " ]");

        for(j=0; j<count; j++){
            array[lower+j] = workSpace[j];
        }
    }
}
