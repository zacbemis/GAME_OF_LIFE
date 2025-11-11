package pkgZBUtils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class ZBIntArray {
    // Protected fields - accessible to subclasses but not external code
    protected int[][] arrayData;
    protected int NUM_ROWS;
    protected int NUM_COLS;
    private static final String INPUT_DIR = "src/test/java/ULTInput/";
    // Constructor
    public ZBIntArray(int numRows, int numCols) {
        if (numRows <= 0 || numCols <= 0) {
            throw new IllegalArgumentException("Array dimensions must be positive: rows=" + numRows + ", cols=" + numCols);
        }
        this.NUM_ROWS = numRows;
        this.NUM_COLS = numCols;
        this.arrayData = new int[numRows][numCols];
    }
    
    public int[] randomizeViaFisherYatesKnuth(int len) {
        // Determine how many elements to randomize (up to len or total elements)
        int totalElements = NUM_ROWS * NUM_COLS;
        int elementsToRandomize = Math.min(len, totalElements);
        
        // Flatten the 2D array into a 1D array
        int[] flatArray = new int[elementsToRandomize];
        
        int index = 0;
        for (int row = 0; row < NUM_ROWS && index < elementsToRandomize; row++) {
            for (int col = 0; col < NUM_COLS && index < elementsToRandomize; col++) {
                flatArray[index++] = arrayData[row][col];
            }
        }
        
        // Shuffle the flattened array using Fisher-Yates
        ZBRandomArray.randomizeIntegerArray(flatArray);
        
        // Copy the shuffled values back into the 2D array
        index = 0;
        for (int row = 0; row < NUM_ROWS && index < elementsToRandomize; row++) {
            for (int col = 0; col < NUM_COLS && index < elementsToRandomize; col++) {
                arrayData[row][col] = flatArray[index++];
            }
        }
        
        // Return the 1D shuffled array
        return flatArray;
    }
    
    public int[][] loadFile(String dataFilePath) {
        try (BufferedReader myReader = new BufferedReader(new FileReader(INPUT_DIR + dataFilePath))) {
            String inputLine;
            int DEFAULT_VALUE = Integer.parseInt(myReader.readLine());
            int MIN_VALUE = DEFAULT_VALUE; 
            int MAX_VALUE = DEFAULT_VALUE;
            inputLine = myReader.readLine();
            int[] rowCol = Arrays.stream(inputLine.split("\\s+"))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            final int NUM_ROWS = rowCol[0]; 
            final int NUM_COLS = rowCol[1];
            // Always resize array to match file dimensions
            if ((NUM_ROWS != arrayData.length) || (NUM_COLS != arrayData[0].length)) {
                try {
                    arrayData = new int[NUM_ROWS][NUM_COLS];
                    this.NUM_ROWS = NUM_ROWS;
                    this.NUM_COLS = NUM_COLS;
                } catch (OutOfMemoryError e) {
                    arrayData = null;
                }
            }
            // fillup with default values first: what is not overwritten will be default values:
            for (int row = 0; row < arrayData.length; ++row) {
                for (int col = 0; col < arrayData[0].length; ++col) {
                    arrayData[row][col] = DEFAULT_VALUE;
                }
            }
            if (arrayData != null) {
                final int ROWNUM_INDEX = 0, COLOFFSET_INDEX = 1, DATA_START_INDEX = 2;
                int curRow = 0, colOffset = 0, rowLength = 0;
                while ((inputLine = myReader.readLine()) != null) {
                    // Process each inputLine here
                    int[] readRow = Arrays.stream(inputLine.split("\\s+"))
                            .mapToInt(Integer::parseInt)
                            .toArray();
                    curRow = readRow[ROWNUM_INDEX];
                    colOffset = readRow[COLOFFSET_INDEX];
                    int readColOffset = DATA_START_INDEX, curWriteCol = colOffset;
                    while (curWriteCol < NUM_COLS && readColOffset < readRow.length) {
                        arrayData[curRow][curWriteCol++] = readRow[readColOffset++];
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            arrayData = null;
        }
        return arrayData;
    }
    
    public void printArray(String label) {
        if (label != null && !label.isEmpty()) {
            System.out.println(label);
        }
        for (int row = 0; row < NUM_ROWS; ++row) {
            System.out.printf("%4d|-->", row);
            for (int col = 0; col < NUM_COLS; ++col) {
                System.out.printf("%4d ", arrayData[row][col]);
            }
            System.out.println();
        }
    }
    
    // Getters for encapsulated fields
    public int[][] getArrayData() {
        return arrayData;
    }
    
    public int getNumRows() {
        return NUM_ROWS;
    }
    
    public int getNumCols() {
        return NUM_COLS;
    }
    
}