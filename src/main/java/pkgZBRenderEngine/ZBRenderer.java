package pkgZBRenderEngine;

import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;
import pkgDriver.ZBSpot;
import pkgZBUtils.ZBWindowManager;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Objects;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static pkgZBRenderEngine.ZBSpot.*;

public class ZBRenderer {
    // Core rendering components
    private ZBWindowManager windowManager;
    private ZBCamera camera;
    protected ZBShaderObject shader;
    private final ZBShaderObject[] shaderObjects = new ZBShaderObject[MAX_SHADER_OBJECTS];
    protected int currentShaderIndex = -1;
    private boolean setShader = false;
    
    // OpenGL handles
    private int vaoID;
    private int vboID;
    private int eboID;
    private FloatBuffer vertexFloatsBuffer;
    private IntBuffer vertexIndicesBuffer;
    
    // Grid parameters
    protected int numRows;
    protected int numCols;
    protected int totalIndices;
    private int tileRows;
    protected int tileCols;
    private int tileWidth = ZBSpot.TILE_LENGTH;
    private int tileHeight = ZBSpot.TILE_LENGTH;
    private int effectivePadding = ZBSpot.TILE_PADDING;
    private int effectiveOffsetX = ZBSpot.TILE_OFFSET;
    private int effectiveOffsetY = ZBSpot.TILE_OFFSET;
    private boolean updateVertexArray = false;
    
    // Geometry configuration (using constants from ZBSpot)
    protected int verticesPerTile = VERTICES_PER_TILE;
    protected int indicesPerTile = TRIANGLES_PER_TILE * INDICES_PER_TRIANGLE;
    protected int floatsPerVertex = COORDINATES_PER_VERTEX;

    // Cached CPU-side data
    private float[] vertexFloatsArray;
    private int[] vertexIndicesArray;
    private Vector4f colorFactor = new Vector4f(1.0f, 0.1f, 0.5f, 1.0f);
    
    public ZBRenderer(ZBWindowManager windowManager, ZBCamera camera) {
        this.windowManager = windowManager;
        this.camera = camera;
    }
    
    public void initOpenGL() {
        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        int[] size = windowManager.getWindowSize();
        glClearColor(0.0f, 0.0f, 1.0f, 1.0f);
        setupShaders();
    }
    
    private void setupShaders() {
        if (shader == null) {
            shader = new ZBShaderObject("vs_0.glsl", "fs_0.glsl");
            shader.compile_shader();
        }
        shader.set_shader_program();
        colorFactor = new Vector4f(1.0f, 0.1f, 0.5f, 1.0f);
    }

    public boolean setShaderObject(int slot, ZBShaderObject shaderObject) {
        if (slot < 0 || slot >= MAX_SHADER_OBJECTS) {
            return false;
        }
        shaderObjects[slot] = shaderObject;
        return true;
    }

    public void setCurrentShaderObjIndex(int shaderIndex, boolean activate) {
        if (shaderIndex < 0 || shaderIndex >= MAX_SHADER_OBJECTS) {
            throw new IllegalArgumentException("Shader index out of range: " + shaderIndex);
        }
        currentShaderIndex = shaderIndex;
        shader = Objects.requireNonNull(shaderObjects[shaderIndex], "ShaderObject not set for slot " + shaderIndex);
        if (activate) {
            shader.set_shader_program();
            setShader = true;
        }
    }

    public void initRendering(int numRows, int numCols) {
        // Store grid dimensions
        setGridDimensions(numRows, numCols);
        
        // Set up OpenGL infrastructure (VAO, VBO, EBO)
        initGLObjects();
        
        // Generate and upload initial geometry (can be overridden by subclasses)
        generateInitialGeometry();
    }
    
    /**
     * Sets the grid dimensions for rendering.
     */
    protected void setGridDimensions(int numRows, int numCols) {
        this.numRows = numRows;
        this.numCols = numCols;
        this.tileRows = numRows;
        this.tileCols = numCols;
    }
    
    /**
     * Template method for generating initial geometry.
     * Default implementation generates a full grid of tiles.
     * Subclasses can override to provide custom geometry generation (e.g., sparse rendering).
     */
    protected void generateInitialGeometry() {
        // Get window dimensions for Y-coordinate calculation
        int[] windowSize = windowManager.getWindowSize();
        int windowHeight = windowSize[1];
        
        // Generate all vertices for the full grid
        float[] vertices = generateTileArrayVertices(
            numRows, numCols, 
            ZBSpot.TILE_LENGTH, ZBSpot.TILE_LENGTH,
            ZBSpot.TILE_PADDING, ZBSpot.TILE_OFFSET,
            windowHeight
        );
        vertexFloatsArray = vertices;
        
        // Generate all indices for the full grid
        int[] indices = generateTileArrayIndices(numRows, numCols);
        vertexIndicesArray = indices;
        
        // Upload geometry to GPU
        uploadGeometryToGPU(vertices, indices);
        
        // Calculate total number of indices to draw
        totalIndices = numRows * numCols * TRIANGLES_PER_TILE * INDICES_PER_TRIANGLE;
    }
    
    /**
     * Uploads vertex and index data to GPU buffers.
     */
    protected void uploadGeometryToGPU(float[] vertices, int[] indices) {
        // Upload vertices to VBO
        vertexFloatsBuffer = BufferUtils.createFloatBuffer(vertices.length);
        vertexFloatsBuffer.put(vertices).flip();
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        glBufferData(GL_ARRAY_BUFFER, vertexFloatsBuffer, GL_STATIC_DRAW);
        
        // Upload indices to EBO
        vertexIndicesBuffer = BufferUtils.createIntBuffer(indices.length);
        vertexIndicesBuffer.put(indices).flip();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, vertexIndicesBuffer, GL_STATIC_DRAW);
    }

    public void renderScene() {
            glfwPollEvents();
            
            // Helper method for updating GPU buffers
            updateGPUBuffers();
            
            renderVertexBuffer();

        // Sleep if configured
        if (pkgZBRenderEngine.ZBSpot.SLEEP_INTERVAL != 0) {
            try {
                Thread.sleep(pkgZBRenderEngine.ZBSpot.SLEEP_INTERVAL);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    protected void loadUniformVariables() {
        shader.set_shader_program();
        shader.loadMatrix4f("uProjMatrix", camera.getProjectionMatrix());
        shader.loadMatrix4f("uViewMatrix", camera.getViewMatrix());
        shader.loadVector4f("COLOR_FACTOR", colorFactor);
    }

    protected void renderVertexBuffer() {
        glDrawElements(GL_TRIANGLES, totalIndices, GL_UNSIGNED_INT, 0L);
    }

    /**
     * Initialize OpenGL objects (VAO, VBO, EBO) without uploading geometry.
     * This sets up the rendering pipeline structure.
     */
    private void initGLObjects() {
        // Create and bind VAO (Vertex Array Object)
        vaoID = glGenVertexArrays();
        glBindVertexArray(vaoID);
        
        // Create and bind VBO (Vertex Buffer Object)
        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        
        // Set up vertex attribute pointer for position (location = 0)
        // We now provide vec3 (X, Y, Z) where Z is always 0.0f
        glVertexAttribPointer(0, COORDINATES_PER_VERTEX, GL_FLOAT, false, 0, 0L);
        glEnableVertexAttribArray(0);
        
        // Create and bind EBO (Element Buffer Object / Index Buffer Object)
        eboID = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        
        // Unbind VAO
        glBindVertexArray(0);
        
        // Bind VAO for rendering
        glBindVertexArray(vaoID);
    }

    public void setTileWidthHeight(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Tile dimensions must be positive: width=" + width + ", height=" + height);
        }
        this.tileWidth = width;
        this.tileHeight = height;
    }

    public int[] getTileWidthHeight() {
        return new int[]{tileWidth, tileHeight};
    }
    
    /**
     * Calculates and sets tile dimensions to fill the window with the given grid size.
     * Accounts for padding and offset to ensure tiles fit within window bounds.
     * If padding/offset would result in tiles that are too small, they are reduced to 0.
     * Centers the grid by adjusting offset to distribute remaining space equally.
     * 
     * @param numRows Number of rows in the grid
     * @param numCols Number of columns in the grid
     */
    public void calculateAndSetTileDimensions(int numRows, int numCols) {
        int[] windowSize = windowManager.getWindowSize();
        int windowWidth = windowSize[0];
        int windowHeight = windowSize[1];
        
        // Start with desired padding values
        this.effectivePadding = ZBSpot.TILE_PADDING;
        int desiredOffset = ZBSpot.TILE_OFFSET;
        
        // Calculate total space needed for inter-tile padding
        int totalInterPadding = (numCols - 1) * effectivePadding;
        int totalInterPaddingVertical = (numRows - 1) * effectivePadding;
        
        // Check if we have enough space with desired offset
        int totalHorizontalPadding = (2 * desiredOffset) + totalInterPadding;
        int totalVerticalPadding = (2 * desiredOffset) + totalInterPaddingVertical;
        
        if (totalHorizontalPadding >= windowWidth || totalVerticalPadding >= windowHeight) {
            // Too much padding - use no padding/offset to fit tiles
            this.effectivePadding = 0;
            desiredOffset = 0;
            totalInterPadding = 0;
            totalInterPaddingVertical = 0;
        }
        
        // Calculate available space for tiles
        int availableWidth = windowWidth - totalInterPadding;
        int availableHeight = windowHeight - totalInterPaddingVertical;
        
        // Calculate tile dimensions
        int tileW = availableWidth / numCols;
        int tileH = availableHeight / numRows;
        
        // Calculate actual space used by tiles and inter-padding
        int usedWidth = (numCols * tileW) + totalInterPadding;
        int usedHeight = (numRows * tileH) + totalInterPaddingVertical;
        
        // Center the grid by distributing remaining space equally on both sides
        this.effectiveOffsetX = Math.max((windowWidth - usedWidth) / 2, 0);
        this.effectiveOffsetY = Math.max((windowHeight - usedHeight) / 2, 0);
        
        setTileWidthHeight(tileW, tileH);
    }

    public void setIndicesArray(int[] indices) {
        if (indices == null) {
            throw new IllegalArgumentException("Indices array cannot be null");
        }
        this.vertexIndicesArray = indices;
    }

    public void setVertexArray(float[] vertices) {
        if (vertices == null) {
            throw new IllegalArgumentException("Vertex array cannot be null");
        }
        this.vertexFloatsArray = vertices;
    }

    public void setUpdateVertexArray(boolean update) {
        this.updateVertexArray = update;
    }

    public void flipVertexArray() {
        if (vertexFloatsBuffer != null) {
            vertexFloatsBuffer.flip();
        }
    }

    public void flipIndexArray() {
        if (vertexIndicesBuffer != null) {
            vertexIndicesBuffer.flip();
        }
    }

    /**
     * Updates GPU buffers with new vertex and index data when updateVertexArray flag is set.
     * This allows dynamic updating of the rendered geometry.
     */
    protected void updateGPUBuffers() {
        if (!updateVertexArray) {
            return;
        }

        if (vertexFloatsArray == null || vertexIndicesArray == null) {
            updateVertexArray = false;
            return;
        }

        // Bind VAO
        glBindVertexArray(vaoID);

        // Update VBO (Vertex Buffer Object)
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        
        // Reallocate buffer if size changed
        if (vertexFloatsBuffer == null || vertexFloatsBuffer.capacity() < vertexFloatsArray.length) {
            vertexFloatsBuffer = BufferUtils.createFloatBuffer(vertexFloatsArray.length);
        } else {
            vertexFloatsBuffer.clear();
        }
        
        vertexFloatsBuffer.put(vertexFloatsArray);
        flipVertexArray();
        glBufferData(GL_ARRAY_BUFFER, vertexFloatsBuffer, GL_DYNAMIC_DRAW);

        // Update IBO (Index Buffer Object)
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        
        // Reallocate buffer if size changed
        if (vertexIndicesBuffer == null || vertexIndicesBuffer.capacity() < vertexIndicesArray.length) {
            vertexIndicesBuffer = BufferUtils.createIntBuffer(vertexIndicesArray.length);
        } else {
            vertexIndicesBuffer.clear();
        }
        
        vertexIndicesBuffer.put(vertexIndicesArray);
        flipIndexArray();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, vertexIndicesBuffer, GL_DYNAMIC_DRAW);

        // Reset flag
        updateVertexArray = false;
    }

    public void setColorFactor(Vector4f colorFactor) {
        this.colorFactor = new Vector4f(colorFactor);
    }

    protected boolean generateTileVertexIndices(int[] indices, int tileIndex, int vertexOffset) {
        // Calculate starting index in the indices array (each tile has 2 triangles * 3 indices)
        int indicesPerTile = TRIANGLES_PER_TILE * INDICES_PER_TRIANGLE;
        int startIndex = tileIndex * indicesPerTile;
        
        // Check if array has enough space
        if (startIndex + indicesPerTile > indices.length) {
            return false;
        }
        
        // Generate indices for 2 triangles that form a square
        // Triangle 1: bottom-left, bottom-right, top-right
        indices[startIndex + 0] = vertexOffset + 0;
        indices[startIndex + 1] = vertexOffset + 1;
        indices[startIndex + 2] = vertexOffset + 2;
        
        // Triangle 2: bottom-left, top-right, top-left
        indices[startIndex + 3] = vertexOffset + 0;
        indices[startIndex + 4] = vertexOffset + 2;
        indices[startIndex + 5] = vertexOffset + 3;
        
        return true;
    }
    
    private int[] generateTileArrayIndices(int numRows, int numCols) {
        // Calculate total number of indices needed
        int totalTiles = numRows * numCols;
        int indicesPerTile = TRIANGLES_PER_TILE * INDICES_PER_TRIANGLE;
        int totalIndices = totalTiles * indicesPerTile;
        
        // Create the indices array
        int[] indices = new int[totalIndices];
        
        // Generate indices for each tile in the grid
        int tileIndex = 0;
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                // Calculate vertex offset for this tile (each tile has 4 vertices)
                int vertexOffset = tileIndex * VERTICES_PER_TILE;
                
                // Generate indices for this tile
                generateTileVertexIndices(indices, tileIndex, vertexOffset);
                
                tileIndex++;
            }
        }
        
        return indices;
    }
    
    protected float calculateTileY(int row, float tileHeight, float padding, float offset, float windowHeight) {
        return windowHeight - effectiveOffsetY - (row + 1) * tileHeight - row * effectivePadding;
    }
    
    protected float calculateTileX(int col, float tileWidth, float padding, float offset) {
        return effectiveOffsetX + col * (tileWidth + effectivePadding);
    }

    protected boolean generateTileGeometry(float[] vertices, int tileIndex, float x, float y, float width, float height) {
        // Calculate starting index in the vertices array (each tile has 4 vertices * 3 coordinates)
        int floatsPerTile = VERTICES_PER_TILE * COORDINATES_PER_VERTEX;
        int startIndex = tileIndex * floatsPerTile;
        
        // Check if array has enough space
        if (startIndex + floatsPerTile > vertices.length) {
            return false;
        }
        
        // Generate 4 vertices for the tile (bottom-left, bottom-right, top-right, top-left)
        // Each vertex now has X, Y, Z coordinates (Z is always 0.0f)
        
        // Bottom-left vertex
        vertices[startIndex + 0] = x;
        vertices[startIndex + 1] = y;
        vertices[startIndex + 2] = 0.0f;
        
        // Bottom-right vertex
        vertices[startIndex + 3] = x + width;
        vertices[startIndex + 4] = y;
        vertices[startIndex + 5] = 0.0f;
        
        // Top-right vertex
        vertices[startIndex + 6] = x + width;
        vertices[startIndex + 7] = y + height;
        vertices[startIndex + 8] = 0.0f;
        
        // Top-left vertex
        vertices[startIndex + 9] = x;
        vertices[startIndex + 10] = y + height;
        vertices[startIndex + 11] = 0.0f;
        
        return true;
    }
    
    private float[] generateTileArrayVertices(int numRows, int numCols, float tileWidth, float tileHeight, float padding, float offset, float windowHeight) {
        // Calculate total number of floats needed
        int totalTiles = numRows * numCols;
        int floatsPerTile = VERTICES_PER_TILE * COORDINATES_PER_VERTEX;
        int totalFloats = totalTiles * floatsPerTile;
        
        // Create the vertices array
        float[] vertices = new float[totalFloats];
        
        // Generate vertices for each tile in the grid
        int tileIndex = 0;
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                // Calculate position for this tile using helper methods
                float x = calculateTileX(col, tileWidth, padding, offset);
                float y = calculateTileY(row, tileHeight, padding, offset, windowHeight);
                
                // Generate geometry for this tile
                generateTileGeometry(vertices, tileIndex, x, y, tileWidth, tileHeight);
                
                tileIndex++;
            }
        }
        
        return vertices;
    }
}
