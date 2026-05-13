import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;


// Manages the game screen and PvP mechanics
public class GamePanel extends JPanel {
    private Board board;
    private String currentPlayer;
    private JProgressBar timerBar;
    private Timer gameTimer;
    private int timeLeft;
    private Set<Point> validMoves;
    private int boardSize;

    // Initializes the game panel with a board of given size
    public GamePanel(int size) {
        this.boardSize = size;
        this.board = new Board(size);
        this.currentPlayer = "wolf";
        this.timeLeft = 30;
        this.validMoves = board.getValidMoves(currentPlayer);
        setLayout(null);

        // Initialize timer bar with custom renderer
        timerBar = new JProgressBar(0, 30) {
            @Override
            public void updateUI() {
                setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
                    @Override
                    protected void paintDeterminate(Graphics g, JComponent c) {
                        Graphics2D g2d = (Graphics2D) g.create();
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int width = getWidth();
                        int height = getHeight();
                        int amountFull = (int) (width * getPercentComplete());
                        g2d.setColor(new Color(128, 128, 128)); // Gray for passed time
                        g2d.fillRect(0, 0, width, height);
                        g2d.setColor(new Color(255, 165, 0)); // Orange for time left
                        g2d.fillRect(0, 0, amountFull, height);
                        g2d.setColor(Color.BLACK);
                        g2d.drawString(getString(), (width - g2d.getFontMetrics().stringWidth(getString())) / 2, height / 2 + 5);
                        g2d.dispose();
                    }
                });
            }
        };
        timerBar.setValue(30);
        timerBar.setStringPainted(true);
        timerBar.setBounds(100, 520, 400, 20); // Moved down with space
        timerBar.setOpaque(false);
        add(timerBar);

        // Initialize buttons
        JButton mainMenuButton = new JButton("Main Menu");
        JButton settingsButton = new JButton("Settings");
        JButton restartButton = new JButton("Restart");
        JButton exitButton = new JButton("Exit");

        mainMenuButton.setBounds(540, 200, 100, 40);
        settingsButton.setBounds(540, 250, 100, 40);
        restartButton.setBounds(540, 300, 100, 40);
        exitButton.setBounds(540, 350, 100, 40);

        styleButton(mainMenuButton);
        styleButton(settingsButton);
        styleButton(restartButton);
        styleButton(exitButton);

        mainMenuButton.addActionListener(e -> {
            // Main Menu functionality left unimplemented
        });
        settingsButton.addActionListener(e -> showSettingsDialog());
        restartButton.addActionListener(e -> restartGame());
        exitButton.addActionListener(e -> System.exit(0));

        add(mainMenuButton);
        add(settingsButton);
        add(restartButton);
        add(exitButton);

        // Mouse listener for tile placement
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int cellSize = 400 / board.getSize();
                int x = (e.getX() - 100) / cellSize;
                int y = (e.getY() - 100) / cellSize;
                Point move = new Point(x, y);
                if (validMoves.contains(move)) {
                    board.placeTile(move, currentPlayer);
                    switchPlayer();
                }
            }
        });

        // Start game timer
        gameTimer = new Timer(1000, e -> updateTimer());
        gameTimer.start();
    }

    // Styles buttons with light brown color
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBackground(new Color(210, 180, 140)); // Light brown
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createLineBorder(new Color(144, 238, 144), 2)); // Light green border
    }

    // Shows settings dialog for board size
    private void showSettingsDialog() {
        Object[] options = {"6x6", "8x8", "10x10"};
        int choice = JOptionPane.showOptionDialog(this,
            "Select Board Size:", "Settings",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, options, "8x8");
        if (choice >= 0) {
            int[] sizes = {6, 8, 10}; // Map choices directly to sizes
            int newSize = sizes[choice];
            if (newSize != boardSize) {
                boardSize = newSize;
                restartGame();
            }
        }
    }

    // Restarts the game with the current board size
    private void restartGame() {
        gameTimer.stop();
        removeAll();
        board = new Board(boardSize);
        currentPlayer = "wolf";
        timeLeft = 30;
        validMoves = board.getValidMoves(currentPlayer);
        add(timerBar);
        addButtons();
        gameTimer.start();
        repaint();
    }

    // Adds buttons to the panel
    private void addButtons() {
        JButton mainMenuButton = new JButton("Main Menu");
        JButton settingsButton = new JButton("Settings");
        JButton restartButton = new JButton("Restart");
        JButton exitButton = new JButton("Exit");

        mainMenuButton.setBounds(540, 200, 100, 40);
        settingsButton.setBounds(540, 250, 100, 40);
        restartButton.setBounds(540, 300, 100, 40);
        exitButton.setBounds(540, 350, 100, 40);

        styleButton(mainMenuButton);
        styleButton(settingsButton);
        styleButton(restartButton);
        styleButton(exitButton);

        mainMenuButton.addActionListener(e -> {
            // Main Menu functionality left unimplemented
        });
        settingsButton.addActionListener(e -> showSettingsDialog());
        restartButton.addActionListener(e -> restartGame());
        exitButton.addActionListener(e -> System.exit(0));

        add(mainMenuButton);
        add(settingsButton);
        add(restartButton);
        add(exitButton);
    }

    // Updates the timer and handles timeout
    private void updateTimer() {
        timeLeft--;
        timerBar.setValue(timeLeft);
        timerBar.setString(timeLeft + "s");
        if (timeLeft <= 0) {
            switchPlayer(); // Pass turn on timeout in PvP
        }
    }

    // Switches the current player
    private void switchPlayer() {
        currentPlayer = currentPlayer.equals("wolf") ? "deer" : "wolf";
        validMoves = board.getValidMoves(currentPlayer);
        timeLeft = 30;
        timerBar.setValue(timeLeft);
        if (validMoves.isEmpty()) {
            currentPlayer = currentPlayer.equals("wolf") ? "deer" : "wolf";
            validMoves = board.getValidMoves(currentPlayer);
            if (validMoves.isEmpty()) {
                endGame();
                return;
            }
        }
        repaint();
    }

    // Ends the game and displays results
    private void endGame() {
        gameTimer.stop();
        int wolfScore = board.getScore("wolf");
        int deerScore = board.getScore("deer");
        String winner = wolfScore > deerScore ? "Wolf" : deerScore > wolfScore ? "Deer" : "Tie";
        JOptionPane.showMessageDialog(this,
            "Game Over! " + winner + " wins!\nWolves: " + wolfScore + ", Deer: " + deerScore,
            "Game Over", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    // Paints the game board and UI elements
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        ImageIcon background = new ImageIcon("forest_background.jpg");
        g2d.drawImage(background.getImage(), 0, 0, getWidth(), getHeight(), this);

        int cellSize = 400 / board.getSize();
        int[][] grid = board.getGrid();
        List<Tile> tiles = board.getTiles();

        // Draw semi-transparent green panel for turn indicator and scores
        g2d.setColor(new Color(34, 139, 34, 180)); // Semi-transparent green
        g2d.fillRect(100, 20, 400, 60);

        // Draw "Wolves vs. Deer" banner with scores
        g2d.setColor(new Color(210, 180, 140)); // Light brown
        g2d.fillRect(200, 30, 200, 40);
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Wolves vs. Deer", 240, 45);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("     " + board.getScore("wolf") + "                 " + board.getScore("deer"), 240, 65);

        // Draw turn indicator
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(currentPlayer.substring(0, 1).toUpperCase() + currentPlayer.substring(1) + "'s Turn", 110, 55);

        // Draw semi-transparent green panel for grid
        g2d.setColor(new Color(34, 139, 34, 180)); // Semi-transparent green
        g2d.fillRect(100, 100, 400, 400);

        // Draw grid with darker green background
        g2d.setColor(new Color(0, 100, 0)); // Darker green
        for (int i = 0; i < board.getSize(); i++) {
            for (int j = 0; j < board.getSize(); j++) {
                g2d.fillRect(100 + j * cellSize, 100 + i * cellSize, cellSize, cellSize);
            }
        }

        // Highlight valid moves with light brown fill
        g2d.setColor(new Color(210, 180, 140)); // Light brown
        for (Point move : validMoves) {
            int x = 100 + move.x * cellSize;
            int y = 100 + move.y * cellSize;
            g2d.fillRect(x, y, cellSize, cellSize);
        }

        // Draw grid lines with thicker light green outline
        g2d.setColor(new Color(144, 238, 144)); // Light green
        g2d.setStroke(new BasicStroke(3)); // Thicker lines
        for (int i = 0; i <= board.getSize(); i++) {
            g2d.drawLine(100, 100 + i * cellSize, 100 + board.getSize() * cellSize, 100 + i * cellSize);
            g2d.drawLine(100 + i * cellSize, 100, 100 + i * cellSize, 100 + board.getSize() * cellSize);
        }

        // Draw tiles, centered in cells
        for (Tile tile : tiles) {
            int iconSize = (int) (cellSize * 0.8);
            int x = 100 + tile.getPosition().x * cellSize + (cellSize - iconSize) / 2;
            int y = 100 + tile.getPosition().y * cellSize + (cellSize - iconSize) / 2;
            tile.getIcon().paintIcon(this, g2d, x, y);
        }

        // Draw semi-transparent green panel for timer
        g2d.setColor(new Color(34, 139, 34, 180)); // Semi-transparent green
        g2d.fillRect(100, 520, 400, 20);
    }
}