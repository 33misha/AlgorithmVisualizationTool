# Algorithm Visualization Tool

A Java Swing application for learning how sorting algorithms and data structures work through step-by-step visualizations.

## Current progress

- Welcome screen and visualization selection menu
- Console Playground page with text output and input support; prompts are written in `ConsolePlayground.java`
- Bubble Sort visualization with numbered boxes, animated swaps, labeled indices, highlighted code, preset examples, and a comparison count
- Queue visualization with interactive Insert, Remove, and Peek operations, preset values, and animated wraparound
- Merge Sort visualization with a complete split tree, workspace, animated copying, code highlights, and comparison count
- Selection Sort visualization with examples, step controls, and a comparison count
- Stack and Linked List visualizations with interactive operations
- Planned order follows the Lafore textbook: Bubble Sort, Selection Sort, Stack, Queue, Linked List, and Merge Sort

## Run

Requires JDK 17 or newer. From the repository root, run:

```sh
javac -d out src/avt/*.java
java -cp out avt.Main
```

In the visualization menu, choose **Bubble Sort**. Select an example and click **Step** for each comparison. Out-of-order boxes glide into each other's positions. **Reset** restores the selected example. This follows the book's full nested loops, including the final comparison with `out > 0`.

For **Queue**, choose an example, select an operation, and press **Step** to follow it. Insert uses the selected preset value. The front and rear arrows wrap across the fixed array slots when needed; **Reset** restores the example.

For **Merge Sort**, press **Step** to follow recursive splits, comparisons, workspace copies, and copy-back. The split tree shows all ranges and highlights the active section. Use the tree's horizontal scrollbar when needed; **Reset** restores the selected example.

For **Selection Sort**, choose an example and press **Step** to compare values, track the minimum, and place it in the sorted section. The **Stack** and **Linked List** screens provide controls for their operations. Each topic is also available from the Console Playground menu.

The console implementations and Swing steppers are separate. The Console Playground accepts numeric menu choices and values, and its **Restart** button starts a fresh session.
