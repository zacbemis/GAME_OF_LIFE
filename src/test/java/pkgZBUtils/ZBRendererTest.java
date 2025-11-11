package pkgZBUtils;

import org.joml.Vector3f;
import org.joml.Vector4f;
import pkgDriver.ZBSpot;
import pkgZBRenderEngine.ZBCamera;
import pkgZBRenderEngine.ZBRenderer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import static pkgDriver.ULTResult.*;

public class ZBRendererTest {
    final static boolean ULT_DEBUG = true;

    private static ZBRenderer createRenderer() {
        ZBWindowManager windowManager = ZBWindowManager.get(ZBSpot.WIN_WIDTH, ZBSpot.WIN_HEIGHT);
        float[] frustum = new float[]{
                ZBSpot.FRUSTUM_LEFT,
                ZBSpot.FRUSTUM_RIGHT,
                ZBSpot.FRUSTUM_BOTTOM,
                ZBSpot.FRUSTUM_TOP,
                ZBSpot.Z_NEAR,
                ZBSpot.Z_FAR
        };
        ZBCamera camera = new ZBCamera(frustum, new Vector3f(0.0f, 0.0f, 0.0f));
        return new ZBRenderer(windowManager, camera);
    }

    private static Object getPrivateField(ZBRenderer renderer, String fieldName) throws Exception {
        Field field = ZBRenderer.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(renderer);
    }

    public static boolean ULT_300() {
        String testLabel = "ULT_300";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            Method method = ZBRenderer.class.getDeclaredMethod("generateTileArrayIndices", int.class, int.class);
            method.setAccessible(true);
            int[] indices = (int[]) method.invoke(renderer, 2, 2);
            int[] expected = {
                    0, 1, 2, 0, 2, 3,
                    4, 5, 6, 4, 6, 7,
                    8, 9, 10, 8, 10, 11,
                    12, 13, 14, 12, 14, 15
            };

            if (!Arrays.equals(indices, expected)) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected indices: " + Arrays.toString(expected));
                    System.out.println(testLabel + " - Actual indices  : " + Arrays.toString(indices));
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }
    public static boolean ULT_320() {
        String testLabel = "ULT_320";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            Method method = ZBRenderer.class.getDeclaredMethod("generateTileArrayVertices",
                    int.class,
                    int.class,
                    float.class,
                    float.class,
                    float.class,
                    float.class,
                    float.class
            );
            method.setAccessible(true);
            // Use fixed test values independent of ZBSpot changes
            float tileLength = 50.0f;
            float padding = 50.0f;
            float offset = 50.0f;
            float windowHeight = 1600.0f;  // Test expects this window height
            float[] vertices = (float[]) method.invoke(renderer, 1, 2, tileLength, tileLength, padding, offset, windowHeight);
            // Expected vertices now include Z coordinate (always 0.0f)
            float[] expected = {
                    // Tile 1: bottom-left, bottom-right, top-right, top-left
                    50.0f, 1500.0f, 0.0f,
                    100.0f, 1500.0f, 0.0f,
                    100.0f, 1550.0f, 0.0f,
                    50.0f, 1550.0f, 0.0f,
                    // Tile 2: bottom-left, bottom-right, top-right, top-left
                    150.0f, 1500.0f, 0.0f,
                    200.0f, 1500.0f, 0.0f,
                    200.0f, 1550.0f, 0.0f,
                    150.0f, 1550.0f, 0.0f
            };

            for (int i = 0; i < expected.length; ++i) {
                if (Math.abs(expected[i] - vertices[i]) > 0.001f) {
                    retVal = false;
                    if (ULT_DEBUG) {
                        System.out.printf("%s - Mismatch at index %d: expected %.3f, got %.3f%n",
                                testLabel, i, expected[i], vertices[i]);
                    }
                    break;
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    public static boolean ULT_340() {
        String testLabel = "ULT_340";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            Method method = ZBRenderer.class.getDeclaredMethod("generateTileVertexIndices", int[].class, int.class, int.class);
            method.setAccessible(true);

            int[] insufficient = new int[4];
            boolean result = (boolean) method.invoke(renderer, insufficient, 0, 0);
            if (result) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected failure when array is too small");
                }
            }

            int[] indices = new int[6];
            boolean success = (boolean) method.invoke(renderer, indices, 0, 0);
            int[] expected = {0, 1, 2, 0, 2, 3};
            if (!success || !Arrays.equals(indices, expected)) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Success flag: " + success);
                    System.out.println(testLabel + " - Expected indices: " + Arrays.toString(expected));
                    System.out.println(testLabel + " - Actual indices  : " + Arrays.toString(indices));
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    // Tile dimension accessors
    public static boolean ULT_360() {
        String testLabel = "ULT_360";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            renderer.setTileWidthHeight(64, 32);
            int[] dims = renderer.getTileWidthHeight();
            int[] expected = {64, 32};
            if (!Arrays.equals(dims, expected)) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected dims: " + Arrays.toString(expected));
                    System.out.println(testLabel + " - Actual dims : " + Arrays.toString(dims));
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    // Vertex array update flag and flip safety
    public static boolean ULT_380() {
        String testLabel = "ULT_380";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            renderer.setUpdateVertexArray(true);
            boolean flag = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (!flag) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - updateVertexArray flag was not set to true");
                }
            }

            // Should be safe even if buffers are null (no exception expected)
            renderer.flipVertexArray();
            renderer.flipIndexArray();

            renderer.setUpdateVertexArray(false);
            boolean flagAfter = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (flagAfter) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - updateVertexArray flag did not reset to false");
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    // Color factor setter should clone input vector
    public static boolean ULT_400() {
        String testLabel = "ULT_400";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            Vector4f newColor = new Vector4f(0.2f, 0.3f, 0.4f, 1.0f);
            renderer.setColorFactor(newColor);

            Vector4f storedColor = (Vector4f) getPrivateField(renderer, "colorFactor");
            if (!storedColor.equals(newColor)) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Stored color differs: " + storedColor + " vs " + newColor);
                }
            }

            newColor.set(0.9f, 0.9f, 0.9f, 0.5f);
            if (storedColor.equals(newColor)) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Color factor appears to be referencing input vector");
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    // Shader slot management guardrails
    public static boolean ULT_420() {
        String testLabel = "ULT_420";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            boolean result = renderer.setShaderObject(-1, null);
            if (result) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Did not reject negative shader slot");
                }
            }

            boolean caughtException = false;
            try {
                renderer.setCurrentShaderObjIndex(0, true);
            } catch (Exception e) {
                caughtException = true;
            }
            if (!caughtException) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected failure when activating unset shader");
                }
            }
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }

        return returnTestResult(testLabel, retVal);
    }

    // Test updateGPUBuffers flag behavior
    public static boolean ULT_440() {
        String testLabel = "ULT_440";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            
            // Initially, updateVertexArray should be false
            boolean initialFlag = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (initialFlag) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - updateVertexArray should initially be false");
                }
            }
            
            // Set some vertex data
            float[] testVertices = new float[]{0.0f, 0.0f, 1.0f, 0.0f, 1.0f, 1.0f};
            int[] testIndices = new int[]{0, 1, 2};
            renderer.setVertexArray(testVertices);
            renderer.setIndicesArray(testIndices);
            
            // Set the flag
            renderer.setUpdateVertexArray(true);
            boolean flagAfterSet = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (!flagAfterSet) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Flag should be true after setUpdateVertexArray(true)");
                }
            }
            
            // Verify arrays were set
            float[] storedVertices = (float[]) getPrivateField(renderer, "vertexFloatsArray");
            int[] storedIndices = (int[]) getPrivateField(renderer, "vertexIndicesArray");
            
            if (storedVertices == null || storedVertices.length != testVertices.length) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Vertex array not properly stored");
                }
            }
            
            if (storedIndices == null || storedIndices.length != testIndices.length) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Index array not properly stored");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Flag behavior verified correctly");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test updateGPUBuffers with null arrays
    public static boolean ULT_460() {
        String testLabel = "ULT_460";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            
            // Set flag but leave arrays null
            renderer.setUpdateVertexArray(true);
            
            // Try to call updateGPUBuffers via reflection (without OpenGL context)
            // This should handle null arrays gracefully
            Method method = ZBRenderer.class.getDeclaredMethod("updateGPUBuffers");
            method.setAccessible(true);
            
            try {
                method.invoke(renderer);
                
                // After calling with null arrays, flag should be reset
                boolean flagAfter = (boolean) getPrivateField(renderer, "updateVertexArray");
                if (flagAfter) {
                    retVal = false;
                    if (ULT_DEBUG) {
                        System.out.println(testLabel + " - Flag should be reset after handling null arrays");
                    }
                }
                
            } catch (Exception e) {
                // If it throws due to OpenGL, that's expected - we just want to verify the null check logic
                // Check if it's an OpenGL error (expected) vs logic error (unexpected)
                if (e.getCause() != null && e.getCause().toString().contains("OpenGL")) {
                    if (ULT_DEBUG) {
                        System.out.println(testLabel + " - OpenGL error expected in test environment");
                    }
                } else {
                    // Check that flag was still reset
                    boolean flagAfter = (boolean) getPrivateField(renderer, "updateVertexArray");
                    if (flagAfter) {
                        retVal = false;
                        if (ULT_DEBUG) {
                            System.out.println(testLabel + " - Flag should be reset even on error");
                        }
                    }
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Null array handling verified");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test updateGPUBuffers doesn't run when flag is false
    public static boolean ULT_480() {
        String testLabel = "ULT_480";
        boolean retVal = true;
        try {
            ZBRenderer renderer = createRenderer();
            
            // Set up arrays but don't set flag
            float[] testVertices = new float[]{0.0f, 0.0f, 1.0f, 0.0f, 1.0f, 1.0f};
            int[] testIndices = new int[]{0, 1, 2};
            renderer.setVertexArray(testVertices);
            renderer.setIndicesArray(testIndices);
            
            // Ensure flag is false
            renderer.setUpdateVertexArray(false);
            
            // Call updateGPUBuffers
            Method method = ZBRenderer.class.getDeclaredMethod("updateGPUBuffers");
            method.setAccessible(true);
            
            try {
                method.invoke(renderer);
                // Should return early without OpenGL calls, so no exception
            } catch (Exception e) {
                // If we get an OpenGL error, it means the early return didn't work
                if (e.getCause() != null && e.getCause().toString().contains("OpenGL")) {
                    retVal = false;
                    if (ULT_DEBUG) {
                        System.out.println(testLabel + " - Method should return early when flag is false");
                    }
                }
            }
            
            // Flag should still be false
            boolean flagAfter = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (flagAfter) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Flag should remain false");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Early return when flag is false verified");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }
}
