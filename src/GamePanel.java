import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * GamePanel.java - View Class
 * 
 * A custom Swing component that renders a Battleship game board.
 * 
 * PROFESSIONAL APPROACH: Instead of using 100 JButtons (beginner approach),
 * this panel uses custom painting with Graphics2D for smooth, scalable rendering.
 * 
 * Features:
 * - Custom paintComponent() for drawing the grid
 * - Color-coded cells (Navy Blue water, Dark Grey ships, Orange hits, White misses)
 * - Mouse click detection for player moves
 * - Smooth hover effects
 * 
 * Benefits over JButton Grid:
 * - Better performance (one component vs 100)
 * - Smoother visual effects
 * - Easier to add animations (e.g., explosion effects)
 * - Resizes cleanly
 * 
 * @author Senior Java Software Architect
 * @version 1.0
 */
public class GamePanel extends JPanel {
    
    private final Board board;
    private final boolean showShips; // If true, show ship positions (for player's own board)
    private boolean isInteractive; // If true, allow clicking (for attacking enemy board)
    
    // Visual configuration
    private static final int CELL_SIZE = 40;
    private static final int GRID_SIZE = Board.BOARD_SIZE * CELL_SIZE;
    private static final int PADDING = 20;
    
    // Color scheme
    private static final Color COLOR_WATER = new Color(30, 60, 114);      // Navy Blue
    private static final Color COLOR_SHIP = new Color(70, 70, 70);        // Dark Grey
    private static final Color COLOR_HIT = new Color(255, 87, 34);        // Orange-Red
    private static final Color COLOR_MISS = new Color(200, 200, 200);     // Light Grey
    private static final Color COLOR_DESTROYED = new Color(178, 34, 34);  // Firebrick Red
    private static final Color COLOR_GRID = new Color(100, 150, 200);     // Light Blue
    private static final Color COLOR_HOVER = new Color(255, 255, 100, 80); // Yellow transparent
    
    // Hover state
    private int hoverRow = -1;
    private int hoverCol = -1;
    
    // Click listener
    private CellClickListener clickListener;
    
    /**
     * Constructor for GamePanel
     * 
     * @param board The Board model to visualize
     * @param showShips Whether to show ship positions (true for own board, false for enemy)
     * @param isInteractive Whether to allow clicking (true for enemy board, false for own)
     */
    public GamePanel(Board board, boolean showShips, boolean isInteractive) {
        this.board = board;
        this.showShips = showShips;
        this.isInteractive = isInteractive;
        
        // Set preferred size for layout manager
        setPreferredSize(new Dimension(GRID_SIZE + 2 * PADDING, GRID_SIZE + 2 * PADDING));
        setBackground(Color.BLACK);
        
        // Add mouse listeners if interactive
        if (isInteractive) {
            setupMouseListeners();
        }
    }
    
    /**
     * Setup mouse listeners for hover and click effects
     */
    private void setupMouseListeners() {
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = (e.getX() - PADDING) / CELL_SIZE;
                int row = (e.getY() - PADDING) / CELL_SIZE;
                
                if (row >= 0 && row < Board.BOARD_SIZE && col >= 0 && col < Board.BOARD_SIZE) {
                    if (hoverRow != row || hoverCol != col) {
                        hoverRow = row;
                        hoverCol = col;
                        repaint();
                    }
                } else {
                    if (hoverRow != -1 || hoverCol != -1) {
                        hoverRow = -1;
                        hoverCol = -1;
                        repaint();
                    }
                }
            }
        });
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                hoverCol = -1;
                repaint();
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = (e.getX() - PADDING) / CELL_SIZE;
                int row = (e.getY() - PADDING) / CELL_SIZE;
                
                if (row >= 0 && row < Board.BOARD_SIZE && col >= 0 && col < Board.BOARD_SIZE) {
                    if (clickListener != null) {
                        clickListener.onCellClicked(row, col);
                    }
                }
            }
        });
    }
    
    /**
     * CORE METHOD: Custom painting logic
     * 
     * This is where the professional UI rendering happens.
     * We override paintComponent to draw exactly what we want.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Use Graphics2D for better rendering quality
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw the game grid
        drawGrid(g2d);
        
        // Draw hover effect (if interactive)
        if (isInteractive && hoverRow >= 0 && hoverCol >= 0) {
            drawHoverEffect(g2d);
        }
    }
    
    /**
     * Draw the 10x10 grid with color-coded cells
     * 
     * Color Legend:
     * - Navy Blue: Empty water
     * - Dark Grey: Ship (only shown on player's own board)
     * - Orange: Hit ship
     * - Light Grey: Miss
     * - Red: Destroyed ship
     */
    private void drawGrid(Graphics2D g2d) {
        for (int row = 0; row < Board.BOARD_SIZE; row++) {
            for (int col = 0; col < Board.BOARD_SIZE; col++) {
                int x = PADDING + col * CELL_SIZE;
                int y = PADDING + row * CELL_SIZE;
                
                // Determine cell color based on state
                Color cellColor = getCellColor(row, col);
                
                // Fill the cell
                g2d.setColor(cellColor);
                g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                
                // Draw cell border
                g2d.setColor(COLOR_GRID);
                g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                
                // Draw special markers for hits/misses
                Board.CellState state = board.getCellState(row, col);
                if (state == Board.CellState.HIT || state == Board.CellState.DESTROYED) {
                    drawX(g2d, x, y, CELL_SIZE);
                } else if (state == Board.CellState.MISS) {
                    drawDot(g2d, x, y, CELL_SIZE);
                }
            }
        }
    }
    
    /**
     * Determine the color of a cell based on its state
     */
    private Color getCellColor(int row, int col) {
        Board.CellState state = board.getCellState(row, col);
        
        switch (state) {
            case SHIP:
                return showShips ? COLOR_SHIP : COLOR_WATER;
            case HIT:
                return COLOR_HIT;
            case DESTROYED:
                return COLOR_DESTROYED;
            case MISS:
                return COLOR_MISS;
            case EMPTY:
            default:
                return COLOR_WATER;
        }
    }
    
    /**
     * Draw a red "X" for hit cells
     */
    private void drawX(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3));
        
        int margin = size / 4;
        g2d.drawLine(x + margin, y + margin, x + size - margin, y + size - margin);
        g2d.drawLine(x + size - margin, y + margin, x + margin, y + size - margin);
    }
    
    /**
     * Draw a white dot for miss cells
     */
    private void drawDot(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(Color.WHITE);
        int dotSize = size / 5;
        int centerX = x + size / 2 - dotSize / 2;
        int centerY = y + size / 2 - dotSize / 2;
        g2d.fillOval(centerX, centerY, dotSize, dotSize);
    }
    
    /**
     * Draw a subtle yellow highlight for hover effect
     */
    private void drawHoverEffect(Graphics2D g2d) {
        int x = PADDING + hoverCol * CELL_SIZE;
        int y = PADDING + hoverRow * CELL_SIZE;
        
        g2d.setColor(COLOR_HOVER);
        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        
        // Re-draw the border
        g2d.setColor(Color.YELLOW);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
    }
    
    /**
     * Set the click listener for this panel
     * 
     * @param listener The listener to notify when a cell is clicked
     */
    public void setCellClickListener(CellClickListener listener) {
        this.clickListener = listener;
    }
    
    /**
     * Enable or disable interactivity (used for turn-based logic)
     * 
     * @param interactive True to allow clicking, false to lock the board
     */
    public void setInteractive(boolean interactive) {
        this.isInteractive = interactive;
        setCursor(interactive ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : 
                               Cursor.getDefaultCursor());
    }
    
    /**
     * Interface for handling cell click events
     */
    public interface CellClickListener {
        void onCellClicked(int row, int col);
    }
}
