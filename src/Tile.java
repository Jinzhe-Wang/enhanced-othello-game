import javax.swing.*;
import java.awt.*;

// Represents a single tile on the board
public class Tile {
    private String type; // "wolf" or "deer"
    private Point position;
    private ImageIcon icon;

    // Initializes a tile with position, type, and scales icon based on board size
    public Tile(int x, int y, String type, int boardSize) {
        this.position = new Point(x, y);
        this.type = type;
        scaleIcon(boardSize);
    }

    // Scales the icon based on board size
    private void scaleIcon(int boardSize) {
        int cellSize = 400 / boardSize;
        int iconSize = (int) (cellSize * 0.8); // 80% of cell size
        ImageIcon originalIcon = new ImageIcon(type + "_icon.png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
        this.icon = new ImageIcon(scaledImage);
    }

    // Flips the tile type and updates the icon
    public void flip(int boardSize) {
        type = type.equals("wolf") ? "deer" : "wolf";
        scaleIcon(boardSize);
    }

    // Gets the tile type
    public String getType() {
        return type;
    }

    // Gets the tile position
    public Point getPosition() {
        return position;
    }

    // Gets the scaled tile icon
    public ImageIcon getIcon() {
        return icon;
    }
}