import java.awt.Color;
import java.util.Random;

public enum Tetromino {
    NoShape(new int[][]{{0, 0}, {0, 0}, {0, 0}, {0, 0}}, new Color(0, 0, 0)),
    ZShape(new int[][]{{0, -1}, {0, 0}, {-1, 0}, {-1, 1}}, new Color(204, 102, 102)),
    SShape(new int[][]{{0, -1}, {0, 0}, {1, 0}, {1, 1}}, new Color(102, 204, 102)),
    LineShape(new int[][]{{0, -1}, {0, 0}, {0, 1}, {0, 2}}, new Color(102, 102, 204)),
    TShape(new int[][]{{-1, 0}, {0, 0}, {1, 0}, {0, 1}}, new Color(204, 204, 102)),
    SquareShape(new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}}, new Color(204, 102, 204)),
    LShape(new int[][]{{-1, -1}, {0, -1}, {0, 0}, {0, 1}}, new Color(102, 204, 204)),
    MirroredLShape(new int[][]{{1, -1}, {0, -1}, {0, 0}, {0, 1}}, new Color(218, 170, 0));

    public final int[][] coords; // Base coordinates
    public final Color color;

    // --- Helper Class to hold coordinate data ---
    public static class ShapeData {
        public final int[][] coords;
        public final Color color; // Keep color for potential use

        // Private constructor for internal use if needed, or keep public
        ShapeData(int[][] c, Color col) {
            this.coords = c;
            this.color = col;
        }

        // Helper methods matching Tetromino's original structure
        public int x(int index) { return coords[index][0]; }
        public int y(int index) { return coords[index][1]; }
    }
    // --- End Helper Class ---

    Tetromino(int[][] coords, Color color) {
        this.coords = coords;
        this.color = color;
    }

    // Get a random Tetromino (excluding NoShape)
    public static Tetromino getRandomShape() {
        Random r = new Random();
        Tetromino[] shapes = values();
        return shapes[r.nextInt(shapes.length - 1) + 1];
    }

    // --- ROTATION METHODS NOW RETURN ShapeData ---

    // Rotate shape left (counter-clockwise)
    public ShapeData rotateLeft() {
        if (this == SquareShape) { // Square doesn't rotate
            // Return ShapeData representing the *current* state
            return new ShapeData(this.coords, this.color);
        }

        int[][] resultCoords = new int[4][2];
        for (int i = 0; i < 4; ++i) {
            resultCoords[i][0] = this.coords[i][1];  // new x = old y
            resultCoords[i][1] = -this.coords[i][0]; // new y = -old x
        }
        // Return a NEW ShapeData object with the calculated coords
        return new ShapeData(resultCoords, this.color);
    }

    // Rotate shape right (clockwise)
    public ShapeData rotateRight() {
        if (this == SquareShape) { // Square doesn't rotate
            return new ShapeData(this.coords, this.color);
        }

        int[][] resultCoords = new int[4][2];
        for (int i = 0; i < 4; ++i) {
            resultCoords[i][0] = -this.coords[i][1]; // new x = -old y
            resultCoords[i][1] = this.coords[i][0];  // new y = old x
        }
        // Return a NEW ShapeData object with the calculated coords
        return new ShapeData(resultCoords, this.color);
    }

    // Helper to get x-coordinate of a specific block within the shape's BASE coords
    public int x(int index) {
        return coords[index][0];
    }

    // Helper to get y-coordinate of a specific block within the shape's BASE coords
    public int y(int index) {
        return coords[index][1];
    }

    // Convenience method to get current shape as ShapeData
    public ShapeData getShapeData() {
        return new ShapeData(this.coords, this.color);
    }
}