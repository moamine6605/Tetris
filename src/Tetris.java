import javax.swing.*;
import java.awt.*;

public class Tetris extends JFrame {

    private Board board;

    public Tetris() {
        initUI();
    }

    private void initUI() {
        board = new Board(this);
        add(board);

        setTitle("Simple Tetris");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false); // Good practice for this layout

        pack(); // *** IMPORTANT: Sizes window based on Board's getPreferredSize ***

        setLocationRelativeTo(null); // Center window
    }


    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            Tetris game = new Tetris();
            game.setVisible(true);
            // Focus the board so key events are captured immediately
            game.board.requestFocusInWindow();
        });
    }
}