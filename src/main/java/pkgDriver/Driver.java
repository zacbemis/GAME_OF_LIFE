package pkgDriver;

import org.joml.Vector3f;
import pkgZBRenderEngine.ZBCamera;
import pkgZBUtils.ZBWindowManager;
import pkgZBRenderEngine.ZBRenderer;
import pkgZBRenderEngine.ZBCARenderer;

import static pkgDriver.ZBSpot.*;

public class Driver {
    public static void main(String[] args) {
        ZBWindowManager my_win = ZBWindowManager.get(WIN_WIDTH, WIN_HEIGHT);
        int numRows = 100;
        int numCols = 150;
        float[] camParams = {FRUSTUM_LEFT, FRUSTUM_RIGHT, FRUSTUM_BOTTOM, FRUSTUM_TOP, Z_NEAR, Z_FAR};
        ZBCamera myCamera = new ZBCamera(camParams, new Vector3f(0, 0, 0.0f));
        
        String configFile = (args.length > 0) ? args[0] : "";
        ZBCARenderer currentScene = new ZBCARenderer(my_win, myCamera, configFile);

        currentScene.initOpenGL();
        currentScene.calculateAndSetTileDimensions(numRows, numCols);
        currentScene.initRendering(numRows, numCols);
        
        if (configFile.isEmpty()) {
            currentScene.seedRandomBoard(25);
        }
        
        currentScene.renderScene();
        my_win.destroyGlfwWindow();
    }
}  //  public class Driver
