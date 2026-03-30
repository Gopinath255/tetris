import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Tetris extends JPanel implements ActionListener, KeyListener {

    private final int ROWS = 20;
    private final int COLS = 10;
    private final int TILE = 30;

    private Timer timer;
    private int[][] board = new int[ROWS][COLS];

    private int[][] currentPiece;
    private int pieceRow = 0;
    private int pieceCol = 3;

    private Random rand = new Random();

    public Tetris() {
        setPreferredSize(new Dimension(COLS * TILE, ROWS * TILE));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        spawnPiece();

        timer = new Timer(500, this);
        timer.start();
    }

    private int[][][] pieces = {
        {{1, 1, 1, 1}},             // I
        {{1, 1}, {1, 1}},           // O
        {{0, 1, 0}, {1, 1, 1}},     // T
        {{1, 0, 0}, {1, 1, 1}},     // L
        {{0, 0, 1}, {1, 1, 1}}      // J
    };

    private void spawnPiece() {
        currentPiece = pieces[rand.nextInt(pieces.length)];
        pieceRow = 0;
        pieceCol = 3;
    }

    private boolean collision(int newRow, int newCol) {
        for (int r = 0; r < currentPiece.length; r++) {
            for (int c = 0; c < currentPiece[r].length; c++) {
                if (currentPiece[r][c] == 0) continue;

                int boardR = newRow + r;
                int boardC = newCol + c;

                if (boardR >= ROWS || boardC < 0 || boardC >= COLS)
                    return true;

                if (boardR >= 0 && board[boardR][boardC] != 0)
                    return true;
            }
        }
        return false;
    }

    private void mergePiece() {
        for (int r = 0; r < currentPiece.length; r++) {
            for (int c = 0; c < currentPiece[r].length; c++) {
                if (currentPiece[r][c] != 0) {
                    board[pieceRow + r][pieceCol + c] = 1;
                }
            }
        }
    }

    private void clearLines() {
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 0) {
                    full = false;
                    break;
                }
            }

            if (full) {
                for (int i = r; i > 0; i--) {
                    board[i] = board[i - 1].clone();
                }
                board[0] = new int[COLS];
                r++;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!collision(pieceRow + 1, pieceCol)) {
            pieceRow++;
        } else {
            mergePiece();
            clearLines();
            spawnPiece();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw board
        g.setColor(Color.GRAY);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] != 0) {
                    g.fillRect(c * TILE, r * TILE, TILE, TILE);
                }
            }
        }

        // Draw current piece
        g.setColor(Color.CYAN);
        for (int r = 0; r < currentPiece.length; r++) {
            for (int c = 0; c < currentPiece[r].length; c++) {
                if (currentPiece[r][c] != 0) {
                    g.fillRect((pieceCol + c) * TILE,
                               (pieceRow + r) * TILE,
                               TILE, TILE);
                }
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            if (!collision(pieceRow, pieceCol - 1)) pieceCol--;
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            if (!collision(pieceRow, pieceCol + 1)) pieceCol++;
        }
        if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            if (!collision(pieceRow + 1, pieceCol)) pieceRow++;
        }
        repaint();
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Tetris");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new Tetris());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
} 
