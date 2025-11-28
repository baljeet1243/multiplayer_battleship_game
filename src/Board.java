import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Board.java - Model Class
 * 
 * Represents a single 10x10 Battleship game board.
 * This class handles ALL game logic but contains NO GUI code.
 * 
 * Responsibilities:
 * - Manage the 10x10 grid state
 * - Place ships on the board (random or manual)
 * - Process attacks and determine hit/miss
 * - Track which cells have been attacked
 * - Determine win condition (all ships destroyed)
 * 
 * Design Pattern: Pure Model (no dependencies on View or Controller)
 * 
 * @author Senior Java Software Architect
 * @version 1.0
 */
public class Board {
    
    public static final int BOARD_SIZE = 10;
    
    /**
     * Cell states for the board grid
     */
    public enum CellState {
        EMPTY,      // Water, not attacked
        SHIP,       // Ship present, not attacked
        MISS,       // Water, attacked (no ship)
        HIT,        // Ship, attacked (hit)
        DESTROYED   // Ship completely destroyed
    }
    
    // The game board grid
    private final CellState[][] grid;
    
    // List of all ships on this board
    private final List<Ship> ships;
    
    // Track which ship occupies each cell (null if no ship)
    private final Ship[][] shipGrid;
    
    private final Random random;
    
    /**
     * Constructor - initializes an empty board
     */
    public Board() {
        grid = new CellState[BOARD_SIZE][BOARD_SIZE];
        shipGrid = new Ship[BOARD_SIZE][BOARD_SIZE];
        ships = new ArrayList<>();
        random = new Random();
        
        // Initialize all cells to EMPTY
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                grid[row][col] = CellState.EMPTY;
                shipGrid[row][col] = null;
            }
        }
    }
    
    /**
     * Randomly place all 5 standard ships on the board.
     * This method ensures ships don't overlap and fit within bounds.
     * 
     * Algorithm:
     * 1. For each ship type, try random positions
     * 2. Check if placement is valid (no overlap, within bounds)
     * 3. If valid, place the ship; otherwise retry
     */
    public void placeShipsRandomly() {
        ships.clear();
        
        // Clear the board
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                grid[row][col] = CellState.EMPTY;
                shipGrid[row][col] = null;
            }
        }
        
        // Place each ship type
        for (Ship.ShipType type : Ship.ShipType.values()) {
            Ship ship = new Ship(type);
            boolean placed = false;
            int attempts = 0;
            
            // Try up to 1000 times to place this ship
            while (!placed && attempts < 1000) {
                int row = random.nextInt(BOARD_SIZE);
                int col = random.nextInt(BOARD_SIZE);
                boolean horizontal = random.nextBoolean();
                
                if (canPlaceShip(ship, row, col, horizontal)) {
                    placeShip(ship, row, col, horizontal);
                    ships.add(ship);
                    placed = true;
                }
                attempts++;
            }
            
            if (!placed) {
                // If we couldn't place a ship after 1000 tries, start over
                placeShipsRandomly();
                return;
            }
        }
    }
    
    /**
     * Check if a ship can be placed at the given position
     * 
     * @param ship The ship to place
     * @param row Starting row
     * @param col Starting column
     * @param horizontal Orientation
     * @return true if placement is valid
     */
    private boolean canPlaceShip(Ship ship, int row, int col, boolean horizontal) {
        int size = ship.getSize();
        
        // Check bounds
        if (horizontal) {
            if (col + size > BOARD_SIZE) return false;
        } else {
            if (row + size > BOARD_SIZE) return false;
        }
        
        // Check for overlaps
        for (int i = 0; i < size; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            
            if (grid[r][c] == CellState.SHIP) {
                return false; // Overlap detected
            }
        }
        
        return true;
    }
    
    /**
     * Place a ship on the board at the specified position
     * WARNING: This method does not validate placement. Use canPlaceShip() first.
     * 
     * @param ship The ship to place
     * @param row Starting row
     * @param col Starting column
     * @param horizontal Orientation
     */
    private void placeShip(Ship ship, int row, int col, boolean horizontal) {
        ship.place(row, col, horizontal);
        int size = ship.getSize();
        
        for (int i = 0; i < size; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            
            grid[r][c] = CellState.SHIP;
            shipGrid[r][c] = ship;
        }
    }
    
    /**
     * Process an attack at the given coordinates.
     * This is the core game logic method.
     * 
     * @param row Row to attack (0-9)
     * @param col Column to attack (0-9)
     * @return true if it's a hit, false if it's a miss or already attacked
     */
    public boolean attack(int row, int col) {
        // Validate coordinates
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        
        CellState current = grid[row][col];
        
        // Check if already attacked
        if (current == CellState.HIT || current == CellState.MISS || current == CellState.DESTROYED) {
            return false; // Already attacked
        }
        
        // Process the attack
        if (current == CellState.SHIP) {
            // Hit!
            grid[row][col] = CellState.HIT;
            Ship hitShip = shipGrid[row][col];
            
            if (hitShip != null) {
                hitShip.hit();
                
                // Check if ship is destroyed
                if (hitShip.isDestroyed()) {
                    markShipAsDestroyed(hitShip);
                }
            }
            
            return true;
        } else {
            // Miss
            grid[row][col] = CellState.MISS;
            return false;
        }
    }
    
    /**
     * Mark a cell as hit (for tracking enemy board where we don't know ship positions)
     * 
     * @param row Row to mark
     * @param col Column to mark
     */
    public void markHit(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            grid[row][col] = CellState.HIT;
        }
    }
    
    /**
     * Mark a cell as miss (for tracking enemy board where we don't know ship positions)
     * 
     * @param row Row to mark
     * @param col Column to mark
     */
    public void markMiss(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            grid[row][col] = CellState.MISS;
        }
    }
    
    /**
     * Mark all cells of a destroyed ship with the DESTROYED state
     * 
     * @param ship The destroyed ship
     */
    private void markShipAsDestroyed(Ship ship) {
        int row = ship.getStartRow();
        int col = ship.getStartCol();
        int size = ship.getSize();
        boolean horizontal = ship.isHorizontal();
        
        for (int i = 0; i < size; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            grid[r][c] = CellState.DESTROYED;
        }
    }
    
    /**
     * Check if all ships on this board are destroyed (game over)
     * 
     * @return true if all ships are destroyed
     */
    public boolean allShipsDestroyed() {
        for (Ship ship : ships) {
            if (!ship.isDestroyed()) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Get the state of a specific cell
     * 
     * @param row Row index (0-9)
     * @param col Column index (0-9)
     * @return The CellState at that position
     */
    public CellState getCellState(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return CellState.EMPTY;
        }
        return grid[row][col];
    }
    
    /**
     * Get the ship at a specific cell (if any)
     * 
     * @param row Row index (0-9)
     * @param col Column index (0-9)
     * @return The Ship at that position, or null if no ship
     */
    public Ship getShipAt(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return null;
        }
        return shipGrid[row][col];
    }
    
    /**
     * Get all ships on this board
     * 
     * @return List of ships
     */
    public List<Ship> getShips() {
        return new ArrayList<>(ships); // Return a copy for safety
    }
    
    /**
     * Get the number of remaining (not destroyed) ships
     * 
     * @return Count of active ships
     */
    public int getRemainingShipCount() {
        int count = 0;
        for (Ship ship : ships) {
            if (!ship.isDestroyed()) {
                count++;
            }
        }
        return count;
    }
}
