package pkgDriver;

import static pkgDriver.ULTResult.*;
import pkgZBUtils.ZBCARendererTest;
import pkgZBUtils.ZBGoLArrayTest;
import pkgZBUtils.ZBPingPongArrayTest;
import pkgZBUtils.ZBRendererTest;

public class ULTDriver {
    public static void main(String[] args) {

        ZBRendererTest.ULT_300();

        ZBRendererTest.ULT_320();

        ZBRendererTest.ULT_340();

        ZBRendererTest.ULT_360();

        ZBRendererTest.ULT_380();

        ZBRendererTest.ULT_400();

        ZBRendererTest.ULT_420();

        ZBRendererTest.ULT_440(); // updateGPUBuffers flag behavior
        ZBRendererTest.ULT_460(); // updateGPUBuffers null handling
        ZBRendererTest.ULT_480(); // updateGPUBuffers early return

        // Game of Life tests
        ZBGoLArrayTest.ULT_500(); // Stable pattern (Block)
        ZBGoLArrayTest.ULT_520(); // Oscillator (Blinker)
        ZBGoLArrayTest.ULT_540(); // Underpopulation
        ZBGoLArrayTest.ULT_560(); // Overpopulation
        ZBGoLArrayTest.ULT_580(); // Reproduction
        ZBGoLArrayTest.ULT_600(); // File loading
        ZBGoLArrayTest.ULT_620(); // File loading + evolution

        // CA Renderer tests
        ZBCARendererTest.ULT_700(); // generateLCVertexArray with pattern
        ZBCARendererTest.ULT_720(); // generateLCVertexArray with empty board

        ZBCARendererTest.ULT_740(); // generateLCVertexArray pattern changes


        ZBCARendererTest.ULT_760(); // renderScene override verification
        ZBCARendererTest.ULT_780(); // onTickUpdate evolution in render loop
        ZBCARendererTest.ULT_800(); // generateLCVertexArray integration

        // Run ULT_200 - Fisher-Yates randomization test
        //ZBPingPongArrayTest.ULT_200();
        
        // Run ULT_220 - File loading test
        //ZBPingPongArrayTest.ULT_220();
        
        // Run ULT_240 - Next nearest neighbor test
        //ZBPingPongArrayTest.ULT_240();
        
    }
}
