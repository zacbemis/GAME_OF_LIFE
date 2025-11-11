package pkgZBUtils;

public class ZBPingPongArray extends ZBIntArray {

    // Package-private fields
    ZBIntArray liveCellArray;
    private ZBIntArray cellArrayB;
    private ZBIntArray cellArrayA;
    ZBIntArray nextCellArray;
    
    int MIN_VALUE;
    int MAX_VALUE;
    int DEFAULT_VALUE;

    // Constructors
    public ZBPingPongArray(int numRows, int numCols) {
        super(numRows, numCols);
        this.DEFAULT_VALUE = 0;
        initArrays(numRows, numCols);
    }
    
    public ZBPingPongArray(int numRows, int numCols, int randMin, int randMax, int defaultValue) {
        super(numRows, numCols);
        this.DEFAULT_VALUE = defaultValue;
        this.MIN_VALUE = randMin;
        this.MAX_VALUE = randMax;
        initArrays(numRows, numCols);
    }
    
    // Public methods
    public void randomizeViaFisherYatesKnuth() {
        // Swap first so nextCellArray gets the current live data
        swapLiveAndNext();
        
        // Now randomize nextCellArray (which has the data we want to randomize)
        int totalElements = NUM_ROWS * NUM_COLS;
        nextCellArray.randomizeViaFisherYatesKnuth(totalElements);
    }

    public void printArray() {
        liveCellArray.printArray("");
    }

    public int getNNNSum(int row, int col) {
        int sum = 0;
        // All 8 surrounding neighbors (orthogonal + diagonal)
        int[][] offsets = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
        };
        
        for (int[] offset : offsets) {
            int newRow = (row + offset[0] + NUM_ROWS) % NUM_ROWS;
            int newCol = (col + offset[1] + NUM_COLS) % NUM_COLS;
            sum += liveCellArray.arrayData[newRow][newCol];
        }
        
        return sum;
    }
    
    public void setCell(int row, int col, int value) {
        nextCellArray.arrayData[row][col] = value;
    }
    
    public void swapLiveAndNext() {
        ZBIntArray temp = liveCellArray;
        liveCellArray = nextCellArray;
        nextCellArray = temp;
    }
    
    public int[][] loadFile(String dataFilePath) {
        nextCellArray.loadFile(dataFilePath);
        swapLiveAndNext();
        return liveCellArray.arrayData;
    }
    
    public ZBIntArray getLiveCellArray() {
        return liveCellArray;
    }
    
    private void initArrays(int numRows, int numCols) {
        cellArrayA = new ZBIntArray(numRows, numCols);
        cellArrayB = new ZBIntArray(numRows, numCols);
        liveCellArray = cellArrayA;
        nextCellArray = cellArrayB;
    }
}
