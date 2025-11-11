package pkgZBUtils;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWVidMode;
import pkgDriver.ZBSpot;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.*;


//Singleton Class
public class ZBWindowManager {
    
    // Singleton instance
    private static ZBWindowManager my_window;
    
    // Fields
    private int ORG_Y;
    private GLFWFramebufferSizeCallback fbCallback;
    private GLFWKeyCallback keyCallback;
    private int WIN_WIDTH;
    private int WIN_HEIGHT;
    private long glfwWindow;
    private boolean isInitialized;
    private int ORG_X;
    private String WINDOW_TITLE;
    GLFWErrorCallback errorCallback;
    
    // Private constructor for singleton
    private ZBWindowManager() {
        this.isInitialized = false;
    }
    
    // Get singleton instance
    public static ZBWindowManager get() {
        if (my_window == null) {
            my_window = new ZBWindowManager();
        }
        return my_window;
    }
    
    public static ZBWindowManager get(int width, int height, int posX, int posY) {
        if (my_window == null) {
            my_window = new ZBWindowManager();
            my_window.WIN_WIDTH = width;
            my_window.WIN_HEIGHT = height;
            my_window.ORG_X = posX;
            my_window.ORG_Y = posY;
            my_window.WINDOW_TITLE = ZBSpot.WINDOW_TITLE;
            my_window.initGlfwWindow();
        }
        return my_window;
    }
    
    public static ZBWindowManager get(int width, int height) {
        if (my_window == null) {
            my_window = new ZBWindowManager();
            my_window.WIN_WIDTH = width;
            my_window.WIN_HEIGHT = height;
            my_window.ORG_X = ZBSpot.WIN_POS_X;
            my_window.ORG_Y = ZBSpot.WIN_POS_Y;
            my_window.WINDOW_TITLE = ZBSpot.WINDOW_TITLE;
            my_window.initGlfwWindow();
        }
        return my_window;
    }
    
    // Methods
    private void initGlfwWindow() {
        glfwSetErrorCallback(errorCallback = GLFWErrorCallback.createPrint(System.err));
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_SAMPLES, 8);
        
        glfwWindow = glfwCreateWindow(WIN_WIDTH, WIN_HEIGHT, WINDOW_TITLE, NULL, NULL);
        if (glfwWindow == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
        
        setupCallbacks();
        GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        glfwSetWindowPos(glfwWindow, ORG_X, ORG_Y);
        glfwMakeContextCurrent(glfwWindow);
        glfwSwapInterval(1);
        glfwShowWindow(glfwWindow);
        
        isInitialized = true;
    }
    
    private void setupCallbacks() {
        glfwSetKeyCallback(glfwWindow, keyCallback = new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE) {
                    glfwSetWindowShouldClose(window, true);
                }
            }
        });

        glfwSetFramebufferSizeCallback(glfwWindow, fbCallback = new GLFWFramebufferSizeCallback() {
            @Override
            public void invoke(long window, int w, int h) {
                if (w > 0 && h > 0) {
                    WIN_WIDTH = w;
                    WIN_HEIGHT = h;
                    glViewport(0, 0, w, h);
                }
            }
        });
    }
    
    public void updateContextToThis() {
        glfwMakeContextCurrent(glfwWindow);
    }
    
    
    public void setWinWidth(int width, int height) {
        this.WIN_WIDTH = width;
        this.WIN_HEIGHT = height;
    }
    
    public int[] getWindowSize() {
        return new int[]{WIN_WIDTH, WIN_HEIGHT};
    }
    
    
    public void swapBuffers() {
        glfwSwapBuffers(glfwWindow);
    }
    
    public void destroyGlfwWindow() {
        glfwDestroyWindow(glfwWindow);
        keyCallback.free();
        fbCallback.free();
    }
    
    public boolean isGlfwWindowClosed() {
        return glfwWindowShouldClose(glfwWindow);
    }
    
    public void cleanup() {
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }
}
