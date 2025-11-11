package pkgZBUtils;

import java.util.Random;

public class ZBRandomArray {
    private static Random random = new Random();
    
    public ZBRandomArray() {
        // Constructor
    }
    
    public static void randomizeIntegerArray(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }
        
        // Fisher-Yates shuffle: iterate from last to first
        for (int i = array.length - 1; i > 0; i--) {
            // Pick a random index from 0 to i (inclusive)
            int j = random.nextInt(i + 1);
            
            // Swap array[i] with array[j]
            int temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }
}
