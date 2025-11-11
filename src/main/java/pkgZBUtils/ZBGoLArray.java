package pkgZBUtils;

import static pkgDriver.ZBSpot.*;

public class ZBGoLArray extends ZBPingPongArray {

    public ZBGoLArray(int numRows, int numCols) {
        super(numRows, numCols);
    }

    /**
     * Applies Conway's Game of Life rules to evolve the board state.
     * Rules:
     * - Any live cell with < 2 live neighbors dies (underpopulation)
     * - Any live cell with 2-3 live neighbors survives
     * - Any live cell with > 3 live neighbors dies (overpopulation)
     * - Any dead cell with exactly 3 live neighbors becomes alive (reproduction)
     */
    public void onTickUpdate() {
        // Calculate next state for each cell based on current live state
        for (int row = 0; row < NUM_ROWS; row++) {
            for (int col = 0; col < NUM_COLS; col++) {
                int liveNeighbors = getNNNSum(row, col);
                int currentState = liveCellArray.arrayData[row][col];
                
                // Apply Conway's Game of Life rules
                if (currentState == CELL_ALIVE) {
                    // Cell is currently alive
                    if (liveNeighbors < MIN_SURVIVE_NEIGHBORS || liveNeighbors > MAX_SURVIVE_NEIGHBORS) {
                        // Dies from underpopulation or overpopulation
                        nextCellArray.arrayData[row][col] = CELL_DEAD;
                    } else {
                        // Survives with 2 or 3 neighbors
                        nextCellArray.arrayData[row][col] = CELL_ALIVE;
                    }
                } else {
                    // Cell is currently dead
                    if (liveNeighbors == REPRODUCTION_NEIGHBORS) {
                        // Becomes alive through reproduction
                        nextCellArray.arrayData[row][col] = CELL_ALIVE;
                    } else {
                        // Stays dead
                        nextCellArray.arrayData[row][col] = CELL_DEAD;
                    }
                }
            }
        }
        
        // Swap buffers to make next state the current state
        swapLiveAndNext();
    }

    public int[] getNumRowsCols() {
        return new int[]{NUM_ROWS, NUM_COLS};
    }

    public boolean loadFromFile(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("Filename cannot be null or empty");
        }
        
        // Load the file into the live cell array
        int[][] loadedData = liveCellArray.loadFile(filename);
        
        if (loadedData == null) {
            return false;
        }
        
        // Update dimensions if they changed during load
        this.NUM_ROWS = liveCellArray.NUM_ROWS;
        this.NUM_COLS = liveCellArray.NUM_COLS;
        
        // Initialize next cell array to match new dimensions if needed
        if (nextCellArray.arrayData.length != NUM_ROWS || 
            nextCellArray.arrayData[0].length != NUM_COLS) {
            nextCellArray.arrayData = new int[NUM_ROWS][NUM_COLS];
            nextCellArray.NUM_ROWS = NUM_ROWS;
            nextCellArray.NUM_COLS = NUM_COLS;
        }
        
        return true;
    }
}
