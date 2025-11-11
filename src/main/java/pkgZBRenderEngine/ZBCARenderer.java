package pkgZBRenderEngine;

import org.joml.Vector4f;
import pkgDriver.ZBSpot;
import pkgZBUtils.ZBGoLArray;
import pkgZBUtils.ZBWindowManager;

import static org.lwjgl.glfw.GLFW.glfwPollEvents;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11.glClearColor;
import static pkgDriver.ZBSpot.*;

public class ZBCARenderer extends ZBRenderer {

    // Visual configuration
    private static final float[] BG_COLOR = new float[]{0.05f, 0.05f, 0.08f, 1.0f};
    private static final Vector4f BOARD_COLOR = new Vector4f(0.8f, 0.8f, 0.8f, 1.0f);

    // Simulation state
    private ZBGoLArray goBoard;
    private final ZBWindowManager curWM;
    private boolean isGoLInitialized = false;
    private int VPT = verticesPerTile; // Vertices per tile, defaults to parent constant.
    private final String golFileName;

    public ZBCARenderer(ZBWindowManager windowManager, ZBCamera camera, String configFile) {
        super(windowManager, camera);
        this.curWM = windowManager;
        this.golFileName = configFile;
        setColorFactor(BOARD_COLOR);
    }

    @Override
    public void initRendering(int numRows, int numCols) {
        if (goBoard == null) {
            goBoard = new ZBGoLArray(numRows, numCols);
        }
        
        // Load GOL pattern from file if provided
        if (golFileName != null && !golFileName.isEmpty()) {
            goBoard.loadFromFile(golFileName);
            // Update dimensions from loaded file
            numRows = goBoard.getLiveCellArray().getNumRows();
            numCols = goBoard.getLiveCellArray().getNumCols();
        }
        
        // Call parent initialization (sets dimensions, creates GL objects, calls generateInitialGeometry)
        super.initRendering(numRows, numCols);
        isGoLInitialized = true;
    }
    
    /**
     * Override to skip initial geometry generation.
     * GOL uses dynamic sparse rendering - geometry is generated each frame in renderScene().
     */
    @Override
    protected void generateInitialGeometry() {
        // Intentionally empty - we generate geometry dynamically each frame
        // This avoids wasting resources on a full grid that will be immediately replaced
        totalIndices = 0; // Will be set when we generate live cell geometry
    }

    @Override
    public void renderScene() {
        // Set background color
        glClearColor(BG_COLOR[0], BG_COLOR[1], BG_COLOR[2], BG_COLOR[3]);
        loadUniformVariables();
        
        while (!curWM.isGlfwWindowClosed()) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            // Generate vertices for live cells (sets updateVertexArray flag)
            generateLCVertexArray();
            
           super.renderScene();

            // Swap buffers to display
            curWM.swapBuffers();
            
            // Evolve the Game of Life to next generation
            if (goBoard != null) {
                goBoard.onTickUpdate();
            }
            

        }
    }

    /**
     * Generates vertex and index arrays for only the live cells.
     * Scans the GOL board and creates geometry only for cells that are alive.
     * This is more efficient than rendering all cells with different colors.
     */
    private void generateLCVertexArray() {
        if (goBoard == null) {
            return;
        }
        
        // First pass: count live cells to allocate arrays
        int liveCellCount = 0;
        int[][] liveArray = goBoard.getLiveCellArray().getArrayData();
        int rows = goBoard.getLiveCellArray().getNumRows();
        int cols = goBoard.getLiveCellArray().getNumCols();
        
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (liveArray[row][col] == CELL_ALIVE) {
                    liveCellCount++;
                }
            }
        }
        
        // Calculate array sizes using parent class variables
        int floatsPerTile = verticesPerTile * floatsPerVertex;
        
        float[] vertices = new float[liveCellCount * floatsPerTile];
        int[] indices = new int[liveCellCount * indicesPerTile];
        
        // Get tile dimensions and window height from parent
        int[] tileDims = getTileWidthHeight();
        int tileW = tileDims[0];
        int tileH = tileDims[1];
        int[] windowSize = curWM.getWindowSize();
        int windowHeight = windowSize[1];
        
        // Second pass: generate geometry for live cells using parent class methods
        int tileIndex = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (liveArray[row][col] == CELL_ALIVE) {
                    // Calculate tile position using parent helper methods (DRY principle)
                    float x = calculateTileX(col, tileW, ZBSpot.TILE_PADDING, ZBSpot.TILE_OFFSET);
                    float y = calculateTileY(row, tileH, ZBSpot.TILE_PADDING, ZBSpot.TILE_OFFSET, windowHeight);
                    
                    // Use parent class methods to generate geometry and indices
                    generateTileGeometry(vertices, tileIndex, x, y, tileW, tileH);
                    generateTileVertexIndices(indices, tileIndex, tileIndex * verticesPerTile);
                    
                    tileIndex++;
                }
            }
        }
        
        // Store in parent class arrays
        setVertexArray(vertices);
        setIndicesArray(indices);
        
        // Update total indices count for rendering
        totalIndices = liveCellCount * indicesPerTile;
        
        // Signal that buffers need to be updated
        setUpdateVertexArray(true);
    }


    public ZBGoLArray getGoBoard() {
        return goBoard;
    }
    
    /**
     * Seeds the Game of Life board with random live cells.
     * 
     * @param densityPercent Percentage of cells that should be alive (0-100)
     */
    public void seedRandomBoard(int densityPercent) {
        if (goBoard == null) {
            throw new IllegalStateException("Board not initialized. Call initRendering() first.");
        }
        
        if (densityPercent < 0 || densityPercent > 100) {
            throw new IllegalArgumentException("Density must be between 0 and 100");
        }
        
        int[][] board = goBoard.getLiveCellArray().getArrayData();
        int rows = goBoard.getLiveCellArray().getNumRows();
        int cols = goBoard.getLiveCellArray().getNumCols();
        int totalCells = rows * cols;
        int liveCells = (totalCells * densityPercent) / 100;
        
        // Fill first portion with live cells, rest with dead cells
        int count = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                board[row][col] = (count++ < liveCells) ? CELL_ALIVE : CELL_DEAD;
            }
        }
        
        // Randomize to distribute live cells evenly
        goBoard.getLiveCellArray().randomizeViaFisherYatesKnuth(totalCells);
    }
}
