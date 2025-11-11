package pkgDriver;

public class ULTResult {
    
    public static boolean returnTestResult(String testLabel, boolean testVar) {
        if (testVar) {
            System.out.printf("%10s: PASS\n", testLabel);
        } else {
            System.out.printf("%10s: FAIL\n", testLabel);
        }
        return testVar;
    }
}
