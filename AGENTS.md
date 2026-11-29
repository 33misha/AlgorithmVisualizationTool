# Project preferences

## Collaboration

- Project scope: Bubble Sort, Selection Sort, Stack, Queue, Linked List, and Merge Sort. Keep future algorithm additions within this list unless the user changes the scope.
- Follow Robert Lafore's *Data Structures and Algorithms in Java* for algorithm behavior. Explain any corrections to the book's listings.
- The user writes console prompts and algorithm implementations with guidance. Preserve that learning workflow unless the user asks for code changes.
- Full implementation help is welcome for Swing visualizations and their supporting UI code.

## Approved visualization design

The user approved the Bubble Sort visualization as the reference for future visualizations. Use `src/avt/BubbleSortPanel.java` as the working example and preserve these defaults unless the user requests a change.

### Appearance

- Keep the existing dark Swing style, teal accents, and deep blue `#002080`.
- Palette: background `#121826`, panels `#1D2638`, teal `#4BDBBE`, primary text `#EEF3FA`, muted text `#A6B4C6`, borders `#37455B`, and light blue labels `#A4BAFF`.
- Use numbered boxes for array values, with fixed index labels below them. Adapt the representation to other data structures while retaining the same visual language.
- Move the boxes themselves smoothly into their new positions. For swaps, use separate curved paths so the values remain distinguishable as they cross.
- Keep index slots fixed while values move. Use small identity tags for duplicates when useful to explain their order.
- Show labeled arrows for the algorithm's indices or pointers; Bubble Sort uses `in`, `in + 1`, and `out`.
- Show the algorithm code beside the array and highlight the executing lines. On narrow windows, place code below the array and allow scrolling.

### Interaction and explanation

- Use manual **Step** controls and a **Reset** button. One Bubble Sort step performs one neighboring comparison and its optional swap.
- Keep animation at a fixed normal speed. The approved swap uses a 160 ms comparison pause followed by a 650 ms glide with easing.
- Disable Step during a move. Reset, preset changes, and Back navigation must leave the array and algorithm state consistent.
- Offer preset examples that teach different cases rather than requiring input. Bubble Sort includes mixed values, the book's example, sorted and reversed arrays, duplicates, negatives and zero, two values, and all-equal values.
- Give a brief explanation of each action, such as which values were compared and whether they swapped.
- Display a comparison count for comparison-based sorts. Additional counters and playback controls require a user request.
- Clearly indicate completion and allow the selected example to be reset.
- Preserve the book's algorithm behavior when creating a stepper; for Bubble Sort, keep strict `>` comparisons and the full nested passes with the corrected `out > 0` boundary.
