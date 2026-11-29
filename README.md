# Algorithm Visualization Tool

A Java Swing application for learning how sorting algorithms and data structures work through step-by-step visualizations.

The approved visual style and interaction conventions for future visualizations are recorded in [AGENTS.md](AGENTS.md).

## Current progress

- Welcome screen and visualization selection menu
- Console Playground page with text output and input support; prompts are written in `ConsolePlayground.java`
- Bubble Sort visualization with numbered boxes, animated swaps, labeled indices, highlighted code, preset examples, and a comparison count
- Navigation to placeholder screens for the remaining topics
- Planned order follows the Lafore textbook: Bubble Sort, Selection Sort, Stack, Queue, Linked List, and Merge Sort

## Run

Requires a JDK. From the repository root, run:

```sh
javac -d out src/avt/*.java
java -cp out avt.Main
```

In the visualization menu, choose **Bubble Sort**. Select an example and click **Step** for each comparison. Out-of-order boxes glide into each other's positions. **Reset** restores the selected example. This follows the book's full nested loops, including the final comparison with `out > 0`.

The console implementation in `BubbleSort.java` remains separate from the Swing stepper.

To check the stepper without opening the GUI:

```sh
javac -d out src/avt/*.java test/avt/*.java
java -cp out avt.BubbleSortStepperTest
```
