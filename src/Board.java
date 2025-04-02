import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Arrays; // For Arrays.copyOf

public class Board extends JPanel implements ActionListener {

    // ... (Constants remain the same) ...
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 22;
    private static final int BLOCK_SIZE = 30;
    private static final int INITIAL_DELAY = 400;

    private Timer timer;
    private boolean isFallingFinished = false;
    private boolean isStarted = false;
    private boolean isPaused = false;
    private boolean isGameOver = false;

    private int numLinesRemoved = 0;
    private int score = 0;
    private int currentX = 0;
    private int currentY = 0;

    private Tetromino currentPieceType; // The type (enum constant)
    private Tetromino nextPieceType;   // The next type
    private int[][] currentCoords;     // The CURRENT coordinates (can be rotated)
    private Color currentColor;        // The color of the current piece

    private Color[][] board;

    public Board(Tetris parent) {
        initBoard();
    }

    private void initBoard() {
        // ... (initBoard remains mostly the same) ...
        setFocusable(true);
        setPreferredSize(new Dimension(BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE));
        setBackground(Color.BLACK);
        addKeyListener(new TAdapter());

        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        // Initialize placeholder coords (4x2 array)
        currentCoords = new int[4][2];
        timer = new Timer(INITIAL_DELAY, this);
    }

    public void startGame() {
        // ... (start of startGame remains the same) ...
        if (isPaused) return;

        isStarted = true;
        isFallingFinished = false;
        isGameOver = false;
        numLinesRemoved = 0;
        score = 0;
        clearBoard();

        nextPieceType = Tetromino.getRandomShape(); // Initialize next type
        newPiece(); // Create the first piece

        timer.setDelay(INITIAL_DELAY); // Reset delay
        timer.start();
        repaint();
    }

    private void clearBoard() {
        // ... (clearBoard remains the same) ...
        for (int i = 0; i < BOARD_HEIGHT; ++i) {
            for (int j = 0; j < BOARD_WIDTH; ++j) {
                board[i][j] = null;
            }
        }
    }

    private void newPiece() {
        currentPieceType = nextPieceType;
        nextPieceType = Tetromino.getRandomShape();
        currentColor = currentPieceType.color;

        // ** CRITICAL: Copy the BASE coordinates from the enum to our mutable currentCoords **
        // Deep copy is essential here!
        for(int i=0; i < 4; i++){
            currentCoords[i] = Arrays.copyOf(currentPieceType.coords[i], currentPieceType.coords[i].length);
        }

        currentX = BOARD_WIDTH / 2;
        int lowestY = 0;
        // Use currentCoords for calculations now
        for(int i=0; i < 4; i++) {
            lowestY = Math.min(lowestY, currentCoords[i][1]); // y is index 1
        }
        currentY = 1 - lowestY;

        // Check game over using the initial position and coords
        if (!tryMove(currentCoords, currentX, currentY)) { // Pass coords directly
            isGameOver = true;
            timer.stop();
            currentPieceType = Tetromino.NoShape; // Visually clear piece
            currentColor = Tetromino.NoShape.color;
            System.out.println("Game Over!");
        }
        isFallingFinished = false; // Ensure it starts falling
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isGameOver || isPaused || !isStarted) { // Added checks
            return;
        }

        if (isFallingFinished) {
            // isFallingFinished is set true after pieceDropped or line clear
            newPiece();
        } else {
            oneLineDown();
        }
        repaint();
    }


    // --- Game Logic ---

    private void oneLineDown() {
        // Try moving using the *current* coordinates down one step
        if (!tryMove(currentCoords, currentX, currentY + 1)) {
            pieceDropped(); // Piece has landed
        } else {
            // If move was successful, update Y position
            currentY++;
        }
    }

    private void dropDown() {
        int newY = currentY;
        // Keep trying to move down using currentCoords
        while (tryMove(currentCoords, currentX, newY + 1)) {
            newY++;
        }
        // Update the final Y position before dropping
        currentY = newY;
        pieceDropped();
    }

    private void pieceDropped() {
        // Add the piece's blocks (using currentCoords) to the board grid
        for (int i = 0; i < 4; ++i) {
            int x = currentX + currentCoords[i][0]; // Use currentCoords
            int y = currentY + currentCoords[i][1]; // Use currentCoords
            if (y >= 0 && y < BOARD_HEIGHT && x >= 0 && x < BOARD_WIDTH) {
                board[y][x] = currentColor; // Use stored color
            }
        }

        removeFullLines(); // Check for and clear lines

        if (!isGameOver) {
            // Signal to create a new piece in the *next* timer cycle (actionPerformed)
            isFallingFinished = true;
        }
        repaint();
    }

    // --- MODIFIED tryMove: Accepts coordinates directly ---
    private boolean tryMove(int[][] pieceCoords, int newX, int newY) {
        for (int i = 0; i < 4; ++i) {
            int x = newX + pieceCoords[i][0]; // Use passed coordinates
            int y = newY + pieceCoords[i][1]; // Use passed coordinates

            if (x < 0 || x >= BOARD_WIDTH || y < 0 || y >= BOARD_HEIGHT) {
                return false; // Out of bounds
            }

            if (y >= 0 && board[y][x] != null) { // Check board collision
                return false;
            }
        }
        // Note: This method ONLY checks validity. It does NOT update the Board's state (currentX/Y/Coords).
        // The calling methods are responsible for updating the state if tryMove returns true.
        return true;
    }


    private void removeFullLines() {
        int numFullLines = 0;
        // ... (logic for removing lines remains the same) ...
        for (int i = BOARD_HEIGHT - 1; i >= 0; --i) {
            boolean lineIsFull = true;
            for (int j = 0; j < BOARD_WIDTH; ++j) {
                if (board[i][j] == null) {
                    lineIsFull = false;
                    break;
                }
            }
            if (lineIsFull) {
                numFullLines++;
                for (int k = i; k > 0; --k) {
                    for (int j = 0; j < BOARD_WIDTH; ++j) {
                        board[k][j] = board[k - 1][j];
                    }
                }
                for (int j = 0; j < BOARD_WIDTH; ++j) {
                    board[0][j] = null;
                }
                i++;
            }
        }

        if (numFullLines > 0) {
            numLinesRemoved += numFullLines;
            score += 10 * numFullLines * numFullLines;
            System.out.println("Lines Cleared: " + numLinesRemoved + ", Score: " + score);
            // Optionally increase speed
            // timer.setDelay(Math.max(50, INITIAL_DELAY - numLinesRemoved * 2));

            // Don't set isFallingFinished here if newPiece handles it
            // Let the normal game loop continue after line clear. If the space
            // is now empty below the current piece, it should fall further.
            // However, standard Tetris usually grants a brief pause/next piece.
            // Setting isFallingFinished = true forces the next piece immediately.
            // isFallingFinished = true; // Force next piece (common behaviour)
        }
    }


    // --- Drawing ---

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBoard(g);
        drawFallingPiece(g);
        drawUI(g); // Draw UI last so it's on top
    }

    private void drawBoard(Graphics g) {
        // ... (drawBoard remains the same) ...
        Dimension size = getSize(); // Get current panel size
        int boardPixelHeight = BOARD_HEIGHT * BLOCK_SIZE;

        // Draw landed pieces
        for (int i = 0; i < BOARD_HEIGHT; ++i) {
            for (int j = 0; j < BOARD_WIDTH; ++j) {
                if (board[i][j] != null) {
                    drawSquare(g, j * BLOCK_SIZE, i * BLOCK_SIZE, board[i][j]);
                }
            }
        }
        // Draw grid lines (optional)
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= BOARD_HEIGHT; i++) {
            g.drawLine(0, i * BLOCK_SIZE, BOARD_WIDTH * BLOCK_SIZE, i * BLOCK_SIZE);
        }
        for (int j = 0; j <= BOARD_WIDTH; j++) {
            g.drawLine(j * BLOCK_SIZE, 0, j * BLOCK_SIZE, boardPixelHeight);
        }
    }

    private void drawFallingPiece(Graphics g) {
        // Use currentCoords and currentColor
        if (currentPieceType != Tetromino.NoShape && !isFallingFinished && !isGameOver) { // Check piece validity
            for (int i = 0; i < 4; ++i) {
                int x = currentX + currentCoords[i][0];
                int y = currentY + currentCoords[i][1];
                if (y >= 0) { // Only draw within visible board rows
                    drawSquare(g, x * BLOCK_SIZE, y * BLOCK_SIZE, currentColor);
                }
            }
        }
    }

    private void drawUI(Graphics g) {
        // ... (drawUI remains mostly the same, but use nextPieceType for preview) ...
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int boardPixelWidth = BOARD_WIDTH * BLOCK_SIZE;
        int boardPixelHeight = BOARD_HEIGHT * BLOCK_SIZE;

        g.setColor(Color.WHITE);
        g.setFont(new Font("Helvetica", Font.BOLD, 16));

        // Position UI elements relative to the board bottom/right
        String scoreMsg = "Score: " + score;
        String linesMsg = "Lines: " + numLinesRemoved;
        g.drawString(scoreMsg, 10, boardPixelHeight + 25);
        g.drawString(linesMsg, 10, boardPixelHeight + 45);

        // Next Piece Preview
        int previewAreaX = boardPixelWidth + BLOCK_SIZE; // Start right of the board
        int previewAreaY = BLOCK_SIZE;
        g.drawString("Next:", previewAreaX, previewAreaY - 5);

        if (nextPieceType != null && nextPieceType != Tetromino.NoShape) {
            // Use the BASE coordinates of the nextPieceType for preview
            int[][] previewCoords = nextPieceType.coords;
            Color previewColor = nextPieceType.color;

            // Simple centering for preview (adjust offsets as needed)
            int minX = 0, maxX = 0, minY = 0, maxY = 0;
            for(int i=0; i < 4; i++) {
                minX = Math.min(minX, previewCoords[i][0]);
                maxX = Math.max(maxX, previewCoords[i][0]);
                minY = Math.min(minY, previewCoords[i][1]);
                maxY = Math.max(maxY, previewCoords[i][1]);
            }
            // Calculate offsets to center the bounding box of the shape
            int shapeWidth = (maxX - minX + 1);
            int shapeHeight = (maxY - minY + 1);
            // Adjust previewAreaX/Y to be the top-left of the drawing area for the piece
            int drawXBase = previewAreaX + (4*BLOCK_SIZE - shapeWidth * BLOCK_SIZE)/2 - minX * BLOCK_SIZE; // Center in a 4-block wide area
            int drawYBase = previewAreaY + (4*BLOCK_SIZE - shapeHeight * BLOCK_SIZE)/2 - minY * BLOCK_SIZE; // Center in a 4-block high area


            for (int i = 0; i < 4; ++i) {
                int x = previewCoords[i][0];
                int y = previewCoords[i][1];
                drawSquare(g, drawXBase + x * BLOCK_SIZE,
                        drawYBase + y * BLOCK_SIZE,
                        previewColor);
            }
        }


        // Messages (Game Over, Paused, Start)
        if (!isStarted) {
            drawMessage(g, "Press S to Start");
        } else if (isPaused) {
            drawMessage(g, "Paused - Press P");
        } else if (isGameOver) {
            drawMessage(g, "Game Over! Score: " + score + " - Press S to Restart");
        }
    }

    private void drawMessage(Graphics g, String message) {
        // ... (drawMessage remains the same) ...
        Font font = new Font("Helvetica", Font.BOLD, 20);
        FontMetrics metrics = getFontMetrics(font);
        int msgWidth = metrics.stringWidth(message);
        int msgHeight = metrics.getHeight();
        int boardPixelWidth = BOARD_WIDTH * BLOCK_SIZE;
        int boardPixelHeight = BOARD_HEIGHT * BLOCK_SIZE;


        g.setColor(new Color(0, 0, 0, 180)); // Semi-transparent black background
        g.fillRect(0, boardPixelHeight / 2 - msgHeight, boardPixelWidth, msgHeight * 2);

        g.setColor(Color.YELLOW);
        g.setFont(font);
        g.drawString(message, (boardPixelWidth - msgWidth) / 2,
                boardPixelHeight / 2 + metrics.getAscent() / 2);
    }


        // Helper to draw a single square with a border
        private void drawSquare(Graphics g, int x, int y, Color color) {
            // --- ADD THIS CHECK ---
            if (color == null || color == Tetromino.NoShape.color) {
                // If the color is null (or the special NoShape color which is black),
                // don't draw anything, or maybe draw an empty cell outline if desired.
                // Returning here prevents the NullPointerException.
                return;
                /* Alternative: Draw an empty outline
                g.setColor(Color.DARK_GRAY); // Or whatever grid color you use
                g.drawRect(x, y, BLOCK_SIZE -1, BLOCK_SIZE -1);
                return;
                */
            }
            // --- END OF ADDED CHECK ---
    
            // Existing drawing code (now safe because color is not null)
            g.setColor(color);
            g.fillRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2);
    
            g.setColor(color.brighter());
            g.drawLine(x, y + BLOCK_SIZE - 1, x, y);
            g.drawLine(x, y, x + BLOCK_SIZE - 1, y);
    
            g.setColor(color.darker());
            g.drawLine(x + 1, y + BLOCK_SIZE - 1, x + BLOCK_SIZE - 1, y + BLOCK_SIZE - 1);
            g.drawLine(x + BLOCK_SIZE - 1, y + BLOCK_SIZE - 1, x + BLOCK_SIZE - 1, y + 1);
        }

    // --- Input Handling ---
    class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            // Handle Start/Restart separately first
            if (e.getKeyCode() == KeyEvent.VK_S) {
                if (!isStarted || isGameOver) {
                    startGame();
                    return; // Don't process other keys if starting/restarting
                }
                // If game is running, 'S' is handled as 'Down' later
            }

            // Ignore input if game not running or piece is invalid (shouldn't happen often)
            if (!isStarted || currentPieceType == Tetromino.NoShape || isGameOver) {
                return;
            }

            int keycode = e.getKeyCode();

            // Toggle Pause (allow even if piece is dropping)
            if (keycode == KeyEvent.VK_P) {
                isPaused = !isPaused;
                if (isPaused) {
                    timer.stop();
                    System.out.println("Paused");
                } else {
                    timer.start();
                    System.out.println("Resumed");
                }
                repaint(); // Update UI to show "Paused" message
                return;
            }

            // Ignore movement if paused
            if (isPaused) {
                return;
            }

            // --- Handle Movement/Rotation ---
            switch (keycode) {
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    // Try moving left using currentCoords
                    if (tryMove(currentCoords, currentX - 1, currentY)) {
                        currentX--; // Update position only if move is valid
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    // Try moving right using currentCoords
                    if (tryMove(currentCoords, currentX + 1, currentY)) {
                        currentX++; // Update position only if move is valid
                    }
                    break;
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W: // Rotate Right (Clockwise)
                    // 1. Calculate potential rotated coordinates based on the *current* piece type's base shape
                    //    Tetris rotation usually pivots around the base shape definition.
                    int[][] potentialRotatedCoords = rotateCoords(currentCoords, true); // Rotate current state clockwise

                    // 2. Check if the move is valid with the potential coordinates
                    if (tryMove(potentialRotatedCoords, currentX, currentY)) {
                        // 3. If valid, UPDATE the currentCoords
                        currentCoords = potentialRotatedCoords;
                    }
                    break;
                // Optional: Rotate Left (e.g., with Q or Z)
                // case KeyEvent.VK_Q:
                //    int[][] potentialRotatedCoordsLeft = rotateCoords(currentCoords, false); // false for counter-clockwise
                //    if (tryMove(potentialRotatedCoordsLeft, currentX, currentY)) {
                //       currentCoords = potentialRotatedCoordsLeft;
                //    }
                //    break;

                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S: // 'S' is now just soft drop when game is running
                    oneLineDown(); // Move one step down
                    break;
                case KeyEvent.VK_SPACE:
                    dropDown(); // Hard drop
                    break;
            }
            repaint(); // Redraw after any potential state change
        }
    }

    // --- Helper method to rotate coordinates ---
    private int[][] rotateCoords(int[][] coordsToRotate, boolean clockwise) {
        // Cannot rotate SquareShape based on type - need to check if current shape IS a square
        // This requires knowing the currentPieceType. A bit messy here.
        // A simpler check: if all relative coords are (0,0),(1,0),(0,1),(1,1) in any order.
        // For now, assume rotation is attempted, tryMove will handle collisions.
        // We should ideally check currentPieceType == Tetromino.SquareShape if possible.

        if (currentPieceType == Tetromino.SquareShape) {
            return coordsToRotate; // Return original if it's a square
        }


        int[][] rotated = new int[4][2];
        for (int i = 0; i < 4; i++) {
            int oldX = coordsToRotate[i][0];
            int oldY = coordsToRotate[i][1];
            if (clockwise) {
                rotated[i][0] = -oldY; // New X = -Old Y
                rotated[i][1] = oldX;  // New Y = Old X
            } else { // Counter-clockwise
                rotated[i][0] = oldY;  // New X = Old Y
                rotated[i][1] = -oldX; // New Y = -Old X
            }
        }
        return rotated;
    }


    // Override getWidth/getHeight to ensure enough space for UI
    @Override
    public Dimension getPreferredSize() {
        // Width: Board + Space for Preview (e.g., 6 blocks wide)
        // Height: Board + Space for Score/Lines (e.g., 60 pixels)
        return new Dimension(
                (BOARD_WIDTH + 6) * BLOCK_SIZE,
                BOARD_HEIGHT * BLOCK_SIZE + 60
        );
    }
    // Remove overriding getWidth()/getHeight() as setPreferredSize() + pack() is better
    // @Override public int getWidth() { ... }
    // @Override public int getHeight() { ... }

} // End Board class