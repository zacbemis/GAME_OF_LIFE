package pkgDriver;

import org.lwjgl.Version;

public class ZBSpot {
    public static int WIN_WIDTH = 2800, WIN_HEIGHT = 1700;
    public static int WIN_POS_X = 50, WIN_POS_Y = 50;
    public static String WINDOW_TITLE = "CSC 133";

    public static final int TILE_LENGTH = 10; // Default tile dimensions (can be overridden)
    public static final int TILE_OFFSET = 20; // Border offset from window edges
    public static final int TILE_PADDING = 10; // Spacing between tiles

    // Game of Life cell state constants
    public static final int CELL_DEAD = 0;
    public static final int CELL_ALIVE = 1;
    
    // Conway's Game of Life rule constants
    public static final int MIN_SURVIVE_NEIGHBORS = 2;
    public static final int MAX_SURVIVE_NEIGHBORS = 3;
    public static final int REPRODUCTION_NEIGHBORS = 3;

    //this replaces the camera settings
    public static final float FRUSTUM_LEFT = 0.0f,   FRUSTUM_RIGHT = (float)WIN_WIDTH,
            FRUSTUM_BOTTOM = 0.0f, FRUSTUM_TOP = (float)WIN_HEIGHT,
            Z_NEAR = 0.0f, Z_FAR = 100.0f;


}
