# Conway's Game of Life - OpenGL Renderer

A high-performance, GPU-accelerated implementation of Conway's Game of Life using Java, OpenGL, and LWJGL. This project demonstrates advanced software engineering principles including Test-Driven Development (TDD), Object-Oriented Programming (OOP), and Object-Oriented Design (OOD).

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![OpenGL](https://img.shields.io/badge/OpenGL-5586A4?style=flat&logo=opengl&logoColor=white)
![LWJGL](https://img.shields.io/badge/LWJGL-3.3.3-blue)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white)

<img width="2798" height="1711" alt="image" src="https://github.com/user-attachments/assets/170ef6ca-f526-49d4-8689-635315d65695" />


## 🎮 Features

- **Real-time GPU Rendering**: Utilizes OpenGL for hardware-accelerated graphics
- **Efficient Sparse Rendering**: Only renders live cells, optimizing performance for large grids
- **Dynamic Grid Sizing**: Automatically calculates tile dimensions to fill the window
- **Configurable Patterns**: Load custom Game of Life patterns from files or generate random configurations
- **Neighbor Sum Algorithm (NNN)**: Efficient 8-neighbor calculation with boundary wrapping
- **Fisher-Yates Shuffle**: Cryptographically sound randomization for initial cell distribution

## 🏗️ Architecture

### Object-Oriented Design Principles

This project follows SOLID principles and demonstrates:

- **Single Responsibility Principle**: Each class has a focused purpose
  - `ZBRenderer`: Core OpenGL rendering logic
  - `ZBCARenderer`: Game of Life-specific rendering (Cellular Automata)
  - `ZBGoLArray`: Game of Life rule implementation
  - `ZBPingPongArray`: Double-buffered state management
  
- **Open/Closed Principle**: Extensible through inheritance
  - `ZBRenderer` provides template methods for custom geometry generation
  - `ZBCARenderer` extends base renderer for sparse cell rendering

- **Dependency Inversion**: High-level modules depend on abstractions
  - Renderer depends on `ZBWindowManager` interface
  - Modular shader system with `ZBShaderObject`

### Package Structure

```
src/
├── main/java/
│   ├── pkgDriver/          # Application entry point and configuration
│   │   ├── Driver.java     # Main class
│   │   └── ZBSpot.java     # Global constants and configuration
│   ├── pkgZBRenderEngine/  # OpenGL rendering engine
│   │   ├── ZBRenderer.java        # Base renderer with OpenGL setup
│   │   ├── ZBCARenderer.java      # Cellular Automata renderer
│   │   ├── ZBCamera.java          # Orthographic camera
│   │   ├── ZBShaderObject.java    # GLSL shader management
│   │   └── ZBSpot.java            # Rendering constants
│   └── pkgZBUtils/         # Utility classes and data structures
│       ├── ZBGoLArray.java        # Game of Life logic
│       ├── ZBPingPongArray.java   # Double-buffered array
│       ├── ZBIntArray.java        # Base integer array with I/O
│       ├── ZBRandomArray.java     # Fisher-Yates implementation
│       └── ZBWindowManager.java   # GLFW window management
└── test/java/              # JUnit test suite (TDD)
    ├── pkgDriver/
    └── pkgZBUtils/
```

## 🔬 Technical Highlights

### 1. OpenGL & LWJGL Integration

The project uses **LWJGL (Lightweight Java Game Library)** for OpenGL bindings:

- **Vertex Buffer Objects (VBO)**: Efficient GPU memory management
- **Element Buffer Objects (EBO)**: Index-based rendering to reduce vertex duplication
- **Vertex Array Objects (VAO)**: Encapsulated vertex attribute configuration
- **GLSL Shaders**: Programmable rendering pipeline with vertex and fragment shaders
- **Orthographic Projection**: 2D rendering with proper coordinate mapping

```java
// Example: Dynamic tile dimension calculation
public void calculateAndSetTileDimensions(int numRows, int numCols) {
    // Calculate available space accounting for padding
    int usedWidth = (numCols * tileW) + totalInterPadding;
    int usedHeight = (numRows * tileH) + totalInterPaddingVertical;
    
    // Center grid by distributing remaining space equally
    this.effectiveOffsetX = Math.max((windowWidth - usedWidth) / 2, 0);
    this.effectiveOffsetY = Math.max((windowHeight - usedHeight) / 2, 0);
}
```

### 2. Neighbor Sum Algorithm (NNN)

Efficient 8-neighbor calculation with **toroidal boundary wrapping**:

```java
public int getNNNSum(int row, int col) {
    int sum = 0;
    int[][] offsets = {
        {-1, -1}, {-1, 0}, {-1, 1},  // Top row
        { 0, -1},          { 0, 1},  // Middle row (skip center)
        { 1, -1}, { 1, 0}, { 1, 1}   // Bottom row
    };
    
    for (int[] offset : offsets) {
        int neighborRow = (row + offset[0] + NUM_ROWS) % NUM_ROWS;
        int neighborCol = (col + offset[1] + NUM_COLS) % NUM_COLS;
        sum += liveCellArray.arrayData[neighborRow][neighborCol];
    }
    return sum;
}
```

### 3. Fisher-Yates Shuffle Algorithm

Unbiased randomization for initial cell distribution:

```java
public static void randomizeIntegerArray(int[] array) {
    Random rand = new Random();
    for (int i = array.length - 1; i > 0; i--) {
        int j = rand.nextInt(i + 1);
        // Swap array[i] and array[j]
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}
```

### 4. Double Buffering (Ping-Pong Pattern)

Prevents race conditions during state updates:

```java
public class ZBPingPongArray {
    protected ZBIntArray liveCellArray;  // Current state
    protected ZBIntArray nextCellArray;  // Next generation
    
    public void swapLiveAndNext() {
        ZBIntArray temp = liveCellArray;
        liveCellArray = nextCellArray;
        nextCellArray = temp;
    }
}
```

### 5. Sparse Rendering Optimization

Only generates geometry for live cells, dramatically improving performance:

```java
// Count live cells first
int liveCellCount = 0;
for (int row = 0; row < rows; row++) {
    for (int col = 0; col < cols; col++) {
        if (liveArray[row][col] == CELL_ALIVE) {
            liveCellCount++;
        }
    }
}

// Allocate exact memory needed
float[] vertices = new float[liveCellCount * floatsPerTile];
int[] indices = new int[liveCellCount * indicesPerTile];
```

## 🧪 Test-Driven Development (TDD)

The project follows TDD methodology with comprehensive JUnit tests:

- **Unit Tests**: Individual component testing
- **Integration Tests**: Cross-module interaction validation
- **Boundary Tests**: Edge case verification (array bounds, neighbor wrapping)
- **Performance Tests**: Validation of optimization strategies

Test coverage includes:
- `ZBIntArrayTest`: Array operations and file I/O
- `ZBPingPongArrayTest`: State swapping and neighbor calculations
- `ZBGoLArrayTest`: Game of Life rule validation
- `ZBRandomArrayTest`: Fisher-Yates correctness verification

## 🚀 Getting Started

### Prerequisites

- **Java Development Kit (JDK)**: Version 11 or higher
- **Gradle**: Build automation (included via wrapper)
- **OpenGL**: 3.3+ compatible graphics driver

### Installation

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd ASSIGNMENT_1
   ```

2. **Build the project**:
   ```bash
   ./gradlew build
   ```

3. **Run the application**:
   ```bash
   ./gradlew run
   ```

   Or with a custom pattern file:
   ```bash
   ./gradlew run --args="pattern.txt"
   ```

### Running Tests

```bash
./gradlew test
```

## 🎨 Configuration

Edit `pkgDriver/ZBSpot.java` to customize:

```java
// Window dimensions
public static int WIN_WIDTH = 2800, WIN_HEIGHT = 1700;

// Tile appearance
public static final int TILE_OFFSET = 20;   // Border from edges
public static final int TILE_PADDING = 10;  // Space between cells

// Game of Life rules
public static final int MIN_SURVIVE_NEIGHBORS = 2;
public static final int MAX_SURVIVE_NEIGHBORS = 3;
public static final int REPRODUCTION_NEIGHBORS = 3;
```

Edit `pkgDriver/Driver.java` to adjust grid size and density:

```java
int numRows = 100;
int numCols = 150;
currentScene.seedRandomBoard(25);  // 25% initial density
```

## 📊 Performance Optimizations

1. **GPU Acceleration**: All rendering happens on the GPU via OpenGL
2. **Sparse Rendering**: Only live cells are rendered (vs. full grid)
3. **Buffer Reuse**: Dynamic vertex buffer updates instead of recreation
4. **Efficient Neighbor Calculation**: Single-pass NNN algorithm with modulo wrapping
5. **Memory Pooling**: Reused arrays for ping-pong buffering

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|---------|
| **Java** | Primary programming language |
| **OpenGL 3.3+** | Hardware-accelerated graphics rendering |
| **LWJGL 3.3.3** | Java bindings for OpenGL, GLFW, and native libraries |
| **GLFW** | Window creation and input handling |
| **JOML** | Java OpenGL Math Library for matrix operations |
| **Gradle** | Build automation and dependency management |
| **JUnit 5** | Unit testing framework |
| **Git** | Version control system |

## 📝 Design Patterns Used

- **Template Method**: `ZBRenderer.generateInitialGeometry()` overridden by subclasses
- **Singleton**: `ZBWindowManager.get()` ensures single window instance
- **Strategy**: Pluggable shader system via `ZBShaderObject`
- **Factory**: Shader compilation and program linking
- **Double Buffering**: Ping-pong arrays for state management

## 🎯 Conway's Game of Life Rules

The simulation implements the classic rules:

1. **Underpopulation**: Live cell with < 2 neighbors dies
2. **Survival**: Live cell with 2-3 neighbors survives
3. **Overpopulation**: Live cell with > 3 neighbors dies
4. **Reproduction**: Dead cell with exactly 3 neighbors becomes alive

## 📄 License

This project is developed for educational purposes at California State University, Sacramento.

**Important**: It is illegal to host this code anywhere outside of csus.edu websites, except for the purpose of coursework at CSUS by registered students.

## 🙏 Acknowledgments

- **LWJGL Team**: For excellent Java-OpenGL bindings
- **Conway, John Horton**: For creating the Game of Life
- **Fisher & Yates**: For the unbiased shuffle algorithm
- **CSU Sacramento Computer Science Department**: For project requirements and guidance

## 📚 Further Reading

- [Conway's Game of Life - Wikipedia](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life)
- [LWJGL Documentation](https://www.lwjgl.org/guide)
- [OpenGL Tutorial](https://learnopengl.com/)
- [Fisher-Yates Shuffle](https://en.wikipedia.org/wiki/Fisher%E2%80%93Yates_shuffle)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)

---

**Built with ❤️ using Java, OpenGL, and modern software engineering practices**
