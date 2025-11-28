/**
 * Ship.java - Model Class
 * 
 * Represents a single ship in the Battleship game.
 * This is a pure data model with no GUI or network logic.
 * 
 * Responsibilities:
 * - Store ship type, size, and current health
 * - Track ship position and orientation on the board
 * - Determine if the ship is destroyed
 * 
 * @author Senior Java Software Architect
 * @version 1.0
 */
public class Ship {
    
    /**
     * Enum defining the 5 standard Battleship ship types
     */
    public enum ShipType {
        CARRIER(5, "Carrier"),
        BATTLESHIP(4, "Battleship"),
        CRUISER(3, "Cruiser"),
        SUBMARINE(3, "Submarine"),
        DESTROYER(2, "Destroyer");
        
        private final int size;
        private final String displayName;
        
        ShipType(int size, String displayName) {
            this.size = size;
            this.displayName = displayName;
        }
        
        public int getSize() {
            return size;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    private final ShipType type;
    private final int size;
    private int health;
    
    // Position on the board
    private int startRow;
    private int startCol;
    private boolean isHorizontal;
    
    /**
     * Constructor for a new Ship
     * 
     * @param type The type of ship (determines size and name)
     */
    public Ship(ShipType type) {
        this.type = type;
        this.size = type.getSize();
        this.health = size; // Ship starts with full health
        this.startRow = -1;  // Not placed yet
        this.startCol = -1;
        this.isHorizontal = true;
    }
    
    /**
     * Place the ship at a specific position
     * 
     * @param row Starting row (0-9)
     * @param col Starting column (0-9)
     * @param horizontal True if ship is horizontal, false if vertical
     */
    public void place(int row, int col, boolean horizontal) {
        this.startRow = row;
        this.startCol = col;
        this.isHorizontal = horizontal;
    }
    
    /**
     * Register a hit on this ship
     */
    public void hit() {
        if (health > 0) {
            health--;
        }
    }
    
    /**
     * Check if the ship is destroyed (health = 0)
     * 
     * @return true if ship is destroyed
     */
    public boolean isDestroyed() {
        return health <= 0;
    }
    
    /**
     * Check if the ship has been placed on the board
     * 
     * @return true if ship has valid coordinates
     */
    public boolean isPlaced() {
        return startRow >= 0 && startCol >= 0;
    }
    
    // Getters
    public ShipType getType() {
        return type;
    }
    
    public int getSize() {
        return size;
    }
    
    public int getHealth() {
        return health;
    }
    
    public int getStartRow() {
        return startRow;
    }
    
    public int getStartCol() {
        return startCol;
    }
    
    public boolean isHorizontal() {
        return isHorizontal;
    }
    
    @Override
    public String toString() {
        return String.format("%s (Size: %d, Health: %d/%d)", 
            type.getDisplayName(), size, health, size);
    }
}
