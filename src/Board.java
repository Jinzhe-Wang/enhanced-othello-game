import java.awt.Point;
import java.util.*;

// Represents the game board and manages tile placements
public class Board {
    private List<Tile> tiles;
    private int[][] grid;
    private int size;

    // Initializes the board with given size
    public Board(int size) {
        this.size = size;
        grid = new int[size][size]; // 0: empty, 1: wolf, 2: deer
        tiles = new ArrayList<>();
        initializeBoard();
    }

    // Sets up initial tiles (four in center)
    private void initializeBoard() {
        int mid = size / 2;
        grid[mid - 1][mid - 1] = 2; // Deer
        grid[mid - 1][mid] = 1;     // Wolf
        grid[mid][mid - 1] = 1;     // Wolf
        grid[mid][mid] = 2;         // Deer
        tiles.add(new Tile(mid - 1, mid - 1, "deer", size));
        tiles.add(new Tile(mid - 1, mid, "wolf", size));
        tiles.add(new Tile(mid, mid - 1, "wolf", size));
        tiles.add(new Tile(mid, mid, "deer", size));
    }

    // Gets valid moves for a player
    public Set<Point> getValidMoves(String playerType) {
        Set<Point> validMoves = new HashSet<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == 0 && isValidMove(new Point(i, j), playerType)) {
                    validMoves.add(new Point(i, j));
                }
            }
        }
        return validMoves;
    }

    // Checks if a move is valid by checking sandwiching in all eight directions
    private boolean isValidMove(Point move, String playerType) {
        if (move.x < 0 || move.x >= size || move.y < 0 || move.y >= size || grid[move.x][move.y] != 0) {
            return false;
        }
        int player = playerType.equals("wolf") ? 1 : 2;
        int opponent = player == 1 ? 2 : 1;
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int[] dir : directions) {
            int dx = dir[0], dy = dir[1];
            int x = move.x + dx, y = move.y + dy;
            boolean foundOpponent = false;

            while (x >= 0 && x < size && y >= 0 && y < size && grid[x][y] == opponent) {
                x += dx;
                y += dy;
                foundOpponent = true;
            }

            if (foundOpponent && x >= 0 && x < size && y >= 0 && y < size && grid[x][y] == player) {
                return true;
            }
        }
        return false;
    }

    // Places a tile and flips opponent tiles
    public void placeTile(Point move, String playerType) {
        if (!isValidMove(move, playerType)) {
            return;
        }
        grid[move.x][move.y] = playerType.equals("wolf") ? 1 : 2;
        tiles.add(new Tile(move.x, move.y, playerType, size));
        flipTiles(move, playerType);
    }

    // Flips tiles after a valid move
    private void flipTiles(Point move, String playerType) {
        int player = playerType.equals("wolf") ? 1 : 2;
        int opponent = player == 1 ? 2 : 1;
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int[] dir : directions) {
            int dx = dir[0], dy = dir[1];
            int x = move.x + dx, y = move.y + dy;
            List<Point> toFlip = new ArrayList<>();

            while (x >= 0 && x < size && y >= 0 && y < size && grid[x][y] == opponent) {
                toFlip.add(new Point(x, y));
                x += dx;
                y += dy;
            }

            if (x >= 0 && x < size && y >= 0 && y < size && grid[x][y] == player) {
                for (Point p : toFlip) {
                    grid[p.x][p.y] = player;
                    for (Tile tile : tiles) {
                        if (tile.getPosition().equals(p)) {
                            tile.flip(size);
                        }
                    }
                }
            }
        }
    }

    // Gets tile count for a player
    public int getScore(String playerType) {
        int count = 0;
        int target = playerType.equals("wolf") ? 1 : 2;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == target) {
                    count++;
                }
            }
        }
        return count;
    }

    // Gets the grid
    public int[][] getGrid() {
        return grid;
    }

    // Gets the board size
    public int getSize() {
        return size;
    }

    // Gets all tiles
    public List<Tile> getTiles() {
        return tiles;
    }
}