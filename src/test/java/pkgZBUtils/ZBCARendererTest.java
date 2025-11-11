package pkgZBUtils;

import org.joml.Vector3f;
import pkgDriver.ZBSpot;
import pkgZBRenderEngine.ZBCARenderer;
import pkgZBRenderEngine.ZBCamera;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static pkgDriver.ULTResult.*;

public class ZBCARendererTest {
    final static boolean ULT_DEBUG = true;

    private static ZBCARenderer createRenderer() {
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
        return new ZBCARenderer(windowManager, camera, "");
    }

    private static Object getPrivateField(Object obj, String fieldName) throws Exception {
        Class<?> clazz = obj.getClass();
        Field field = null;
        
        // Try to find field in current class or superclass
        while (clazz != null && field == null) {
            try {
                field = clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        
        if (field == null) {
            throw new NoSuchFieldException(fieldName);
        }
        
        field.setAccessible(true);
        return field.get(obj);
    }

    // Test generateLCVertexArray with a simple pattern
    public static boolean ULT_700() {
        String testLabel = "ULT_700";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize GOL board directly without OpenGL
            // We need to set up the board and parent class variables manually
            ZBGoLArray goBoard = new ZBGoLArray(4, 4);
            
            // Set the goBoard in the renderer using reflection
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            // Create a 2x2 block pattern in center
            goBoard.getLiveCellArray().arrayData[1][1] = 1;
            goBoard.getLiveCellArray().arrayData[1][2] = 1;
            goBoard.getLiveCellArray().arrayData[2][1] = 1;
            goBoard.getLiveCellArray().arrayData[2][2] = 1;
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Initial pattern:");
                goBoard.printArray();
            }
            
            // Call generateLCVertexArray via reflection
            Method method = ZBCARenderer.class.getDeclaredMethod("generateLCVertexArray");
            method.setAccessible(true);
            method.invoke(renderer);
            
            // Verify vertex array was populated
            float[] vertexArray = (float[]) getPrivateField(renderer, "vertexFloatsArray");
            int[] indexArray = (int[]) getPrivateField(renderer, "vertexIndicesArray");
            int totalIndices = (int) getPrivateField(renderer, "totalIndices");
            
            if (vertexArray == null) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Vertex array is null");
                }
                return returnTestResult(testLabel, retVal);
            }
            
            if (indexArray == null) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Index array is null");
                }
                return returnTestResult(testLabel, retVal);
            }
            
            // We have 4 live cells, each with 4 vertices * 3 floats = 12 floats per cell
            int expectedFloats = 4 * 4 * 3; // 4 cells * 4 vertices * 3 coords (X, Y, Z)
            if (vertexArray.length != expectedFloats) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected " + expectedFloats + " floats, got " + vertexArray.length);
                }
            }
            
            // We have 4 live cells, each with 6 indices (2 triangles * 3)
            int expectedIndices = 4 * 6;
            if (indexArray.length != expectedIndices) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected " + expectedIndices + " indices, got " + indexArray.length);
                }
            }
            
            if (totalIndices != expectedIndices) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - totalIndices should be " + expectedIndices + ", got " + totalIndices);
                }
            }
            
            // Verify updateVertexArray flag was set
            boolean updateFlag = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (!updateFlag) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - updateVertexArray flag was not set");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Vertex array length: " + vertexArray.length);
                System.out.println(testLabel + " - Index array length: " + indexArray.length);
                System.out.println(testLabel + " - Total indices: " + totalIndices);
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test generateLCVertexArray with no live cells
    public static boolean ULT_720() {
        String testLabel = "ULT_720";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize GOL board directly without OpenGL
            ZBGoLArray goBoard = new ZBGoLArray(3, 3);
            
            // Set the goBoard in the renderer using reflection
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Empty board:");
                goBoard.printArray();
            }
            
            // Call generateLCVertexArray via reflection
            Method method = ZBCARenderer.class.getDeclaredMethod("generateLCVertexArray");
            method.setAccessible(true);
            method.invoke(renderer);
            
            // Verify arrays are empty
            float[] vertexArray = (float[]) getPrivateField(renderer, "vertexFloatsArray");
            int[] indexArray = (int[]) getPrivateField(renderer, "vertexIndicesArray");
            int totalIndices = (int) getPrivateField(renderer, "totalIndices");
            
            if (vertexArray.length != 0) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected empty vertex array, got length " + vertexArray.length);
                }
            }
            
            if (indexArray.length != 0) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected empty index array, got length " + indexArray.length);
                }
            }
            
            if (totalIndices != 0) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected totalIndices = 0, got " + totalIndices);
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Correctly generated empty arrays for dead board");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test generateLCVertexArray updates correctly when pattern changes
    public static boolean ULT_740() {
        String testLabel = "ULT_740";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize GOL board directly without OpenGL
            ZBGoLArray goBoard = new ZBGoLArray(5, 5);
            
            // Set the goBoard in the renderer using reflection
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            // First pattern: single cell
            goBoard.getLiveCellArray().arrayData[2][2] = 1;
            
            // Generate arrays
            Method method = ZBCARenderer.class.getDeclaredMethod("generateLCVertexArray");
            method.setAccessible(true);
            method.invoke(renderer);
            
            int totalIndices1 = (int) getPrivateField(renderer, "totalIndices");
            int expectedIndices1 = 1 * 6; // 1 cell * 6 indices
            
            if (totalIndices1 != expectedIndices1) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - First pattern: expected " + expectedIndices1 + " indices, got " + totalIndices1);
                }
            }
            
            // Second pattern: add more cells (blinker)
            goBoard.getLiveCellArray().arrayData[2][1] = 1;
            goBoard.getLiveCellArray().arrayData[2][3] = 1;
            
            // Regenerate arrays
            method.invoke(renderer);
            
            int totalIndices2 = (int) getPrivateField(renderer, "totalIndices");
            int expectedIndices2 = 3 * 6; // 3 cells * 6 indices
            
            if (totalIndices2 != expectedIndices2) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Second pattern: expected " + expectedIndices2 + " indices, got " + totalIndices2);
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Pattern 1 indices: " + totalIndices1);
                System.out.println(testLabel + " - Pattern 2 indices: " + totalIndices2);
                System.out.println(testLabel + " - Arrays correctly updated when pattern changed");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test that renderScene is properly overridden and has GOL board initialized
    public static boolean ULT_760() {
        String testLabel = "ULT_760";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize the renderer
            ZBGoLArray goBoard = new ZBGoLArray(5, 5);
            
            // Set the goBoard in the renderer using reflection
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            // Set up a simple pattern
            goBoard.getLiveCellArray().arrayData[2][2] = 1;
            goBoard.getLiveCellArray().arrayData[2][3] = 1;
            goBoard.getLiveCellArray().arrayData[2][1] = 1;
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Initial pattern:");
                goBoard.printArray();
            }
            
            // Verify renderScene method exists and is overridden
            Method renderSceneMethod = ZBCARenderer.class.getMethod("renderScene");
            if (renderSceneMethod == null) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - renderScene method not found");
                }
            }
            
            // Verify it's declared in ZBCARenderer (overridden)
            Method declaredMethod = ZBCARenderer.class.getDeclaredMethod("renderScene");
            if (declaredMethod == null) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - renderScene not overridden in ZBCARenderer");
                }
            }
            
            // Verify goBoard can be retrieved
            ZBGoLArray retrievedBoard = renderer.getGoBoard();
            if (retrievedBoard == null) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - GOL board not accessible");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - renderScene override verified");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test that onTickUpdate is called and pattern evolves
    public static boolean ULT_780() {
        String testLabel = "ULT_780";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize with blinker pattern
            ZBGoLArray goBoard = new ZBGoLArray(5, 5);
            
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            // Create horizontal blinker
            goBoard.getLiveCellArray().arrayData[2][1] = 1;
            goBoard.getLiveCellArray().arrayData[2][2] = 1;
            goBoard.getLiveCellArray().arrayData[2][3] = 1;
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Initial horizontal blinker:");
                goBoard.printArray();
            }
            
            // Manually call onTickUpdate (simulating what renderScene does)
            goBoard.onTickUpdate();
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - After onTickUpdate (should be vertical):");
                goBoard.printArray();
            }
            
            // Verify it became vertical
            if (goBoard.getLiveCellArray().arrayData[1][2] != 1 ||
                goBoard.getLiveCellArray().arrayData[2][2] != 1 ||
                goBoard.getLiveCellArray().arrayData[3][2] != 1) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Pattern did not evolve correctly");
                }
            }
            
            // Verify horizontal cells are now dead
            if (goBoard.getLiveCellArray().arrayData[2][1] != 0 ||
                goBoard.getLiveCellArray().arrayData[2][3] != 0) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Old cells did not die");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - onTickUpdate evolution verified");
            }
            
        } catch (Exception e) {
            retVal = false;
            if (ULT_DEBUG) {
                e.printStackTrace();
            }
        }
        
        return returnTestResult(testLabel, retVal);
    }

    // Test generateLCVertexArray is called and updates arrays correctly
    public static boolean ULT_800() {
        String testLabel = "ULT_800";
        boolean retVal = true;
        try {
            ZBCARenderer renderer = createRenderer();
            
            // Initialize with a pattern
            ZBGoLArray goBoard = new ZBGoLArray(4, 4);
            
            Field goBoardField = ZBCARenderer.class.getDeclaredField("goBoard");
            goBoardField.setAccessible(true);
            goBoardField.set(renderer, goBoard);
            
            // Create 3 live cells
            goBoard.getLiveCellArray().arrayData[1][1] = 1;
            goBoard.getLiveCellArray().arrayData[1][2] = 1;
            goBoard.getLiveCellArray().arrayData[2][1] = 1;
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - Pattern with 3 live cells:");
                goBoard.printArray();
            }
            
            // Call generateLCVertexArray
            Method method = ZBCARenderer.class.getDeclaredMethod("generateLCVertexArray");
            method.setAccessible(true);
            method.invoke(renderer);
            
            // Verify arrays were created
            float[] vertexArray = (float[]) getPrivateField(renderer, "vertexFloatsArray");
            int[] indexArray = (int[]) getPrivateField(renderer, "vertexIndicesArray");
            int totalIndices = (int) getPrivateField(renderer, "totalIndices");
            
            // 3 cells * 4 vertices * 3 floats = 36 floats
            int expectedFloats = 3 * 4 * 3;
            if (vertexArray == null || vertexArray.length != expectedFloats) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected " + expectedFloats + " floats, got " + 
                        (vertexArray == null ? "null" : vertexArray.length));
                }
            }
            
            // 3 cells * 6 indices = 18 indices
            int expectedIndices = 3 * 6;
            if (indexArray == null || indexArray.length != expectedIndices) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - Expected " + expectedIndices + " indices, got " + 
                        (indexArray == null ? "null" : indexArray.length));
                }
            }
            
            if (totalIndices != expectedIndices) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - totalIndices should be " + expectedIndices + ", got " + totalIndices);
                }
            }
            
            // Verify updateVertexArray flag was set
            boolean updateFlag = (boolean) getPrivateField(renderer, "updateVertexArray");
            if (!updateFlag) {
                retVal = false;
                if (ULT_DEBUG) {
                    System.out.println(testLabel + " - updateVertexArray flag should be set");
                }
            }
            
            if (ULT_DEBUG) {
                System.out.println(testLabel + " - generateLCVertexArray integration verified");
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
