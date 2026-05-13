import javax.swing.*;

// Main class to start the game
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Balance of the Wild");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(700, 600); // Increased width to accommodate buttons
            frame.setLocationRelativeTo(null);
            GamePanel gamePanel = new GamePanel(8); // Default 8x8
            frame.setContentPane(gamePanel);
            frame.setVisible(true);
        });
    }
}