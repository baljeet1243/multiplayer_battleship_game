import java.awt.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.*;

/**
 * BattleshipGame.java - Main Entry Point
 * 
 * This is the main class that ties everything together.
 * It provides the connection dialog and launches the game window.
 * 
 * ARCHITECTURE OVERVIEW:
 * 1. User chooses "Host Game" or "Join Game"
 * 2. Connection is established via NetworkManager
 * 3. Game window opens with two boards (My Board, Enemy Board)
 * 4. Turn-based gameplay with visual feedback
 * 5. Game over detection with winner popup
 * 
 * MVC PATTERN IMPLEMENTATION:
 * - Model: Board.java, Ship.java (game logic, no GUI)
 * - View: GamePanel.java (custom rendering, no logic)
 * - Controller: NetworkManager.java (handles communication)
 * - Main: BattleshipGame.java (orchestrates everything)
 * 
 * @author Senior Java Software Architect
 * @version 1.0
 */
public class BattleshipGame extends JFrame {
    
    // Network configuration
    private static final int PORT = 5000;
    
    // Game state
    private final Board myBoard;
    private final Board enemyBoard;
    private final NetworkManager networkManager;
    private boolean isMyTurn;
    private final boolean isHost;
    private boolean gameStarted;
    
    // UI Components
    private GamePanel myBoardPanel;
    private GamePanel enemyBoardPanel;
    private JTextArea gameLog;
    private JLabel statusLabel;
    
    /**
     * Constructor - sets up the game window
     * 
     * @param isHost True if this player is hosting, false if joining
     */
    public BattleshipGame(boolean isHost) {
        this.isHost = isHost;
        this.isMyTurn = isHost; // Host goes first
        this.gameStarted = false;
        
        // Initialize boards
        myBoard = new Board();
        myBoard.placeShipsRandomly(); // Automatically place ships
        
        enemyBoard = new Board(); // Empty board (we don't know enemy ship positions)
        
        // Setup the UI
        setupUI();
        
        // Setup network manager
        networkManager = new NetworkManager();
        networkManager.setMessageHandler(this::handleNetworkMessage);
        networkManager.setDisconnectHandler(this::handleDisconnect);
        
        // Initialize connection
        initializeConnection();
    }
    
    /**
     * UI SETUP: Create the game window layout
     * 
     * LAYOUT STRUCTURE:
     * ┌─────────────────────────────────────┐
     * │        Status Bar (Top)             │
     * ├─────────────┬───────────────────────┤
     * │   My Board  │    Enemy Board        │
     * │  (can see   │   (attack here)       │
     * │   ships)    │                       │
     * ├─────────────┴───────────────────────┤
     * │      Game Log (Scrolling Text)      │
     * └─────────────────────────────────────┘
     */
    private void setupUI() {
        setTitle("Battleship - " + (isHost ? "Host" : "Client"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Top: Status bar
        statusLabel = new JLabel("Waiting for opponent...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(Color.YELLOW);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.NORTH);
        
        // Center: Two game boards side by side
        JPanel boardsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        boardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        boardsPanel.setBackground(Color.BLACK);
        
        // Left: My Board (show ships, not interactive)
        JPanel myBoardContainer = createBoardContainer("My Fleet", true);
        myBoardPanel = new GamePanel(myBoard, true, false);
        myBoardContainer.add(myBoardPanel, BorderLayout.CENTER);
        boardsPanel.add(myBoardContainer);
        
        // Right: Enemy Board (hide ships, interactive for attacking)
        JPanel enemyBoardContainer = createBoardContainer("Enemy Waters", false);
        enemyBoardPanel = new GamePanel(enemyBoard, false, true);
        enemyBoardPanel.setCellClickListener(this::onEnemyBoardClicked);
        enemyBoardContainer.add(enemyBoardPanel, BorderLayout.CENTER);
        boardsPanel.add(enemyBoardContainer);
        
        add(boardsPanel, BorderLayout.CENTER);
        
        // Bottom: Game log
        gameLog = new JTextArea(8, 50);
        gameLog.setEditable(false);
        gameLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        gameLog.setBackground(new Color(20, 20, 20));
        gameLog.setForeground(Color.GREEN);
        JScrollPane scrollPane = new JScrollPane(gameLog);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Game Log"));
        add(scrollPane, BorderLayout.SOUTH);
        
        // Window configuration
        pack();
        setLocationRelativeTo(null); // Center on screen
        setResizable(false);
        
        // Log initial message
        logMessage("Welcome to Battleship!");
        logMessage("Your ships have been randomly placed.");
        logMessage("Ships: Carrier(5), Battleship(4), Cruiser(3), Submarine(3), Destroyer(2)");
    }
    
    /**
     * Helper method to create a titled container for a board
     */
    private JPanel createBoardContainer(String title, boolean isMyBoard) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.BLACK);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(isMyBoard ? Color.GREEN : Color.RED);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        container.add(titleLabel, BorderLayout.NORTH);
        
        return container;
    }
    
    /**
     * NETWORK INITIALIZATION: Establish connection
     * 
     * If host: Start a server socket and wait for a client
     * If client: Connect to the host's IP address
     */
    private void initializeConnection() {
        if (isHost) {
            // Host: Start server in background thread
            new Thread(() -> {
                try {
                    logMessage("Waiting for opponent to join...");
                    logMessage("Your IP address: " + java.net.InetAddress.getLocalHost().getHostAddress());
                    logMessage("Opponent should connect to port " + PORT);
                    
                    try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                        Socket clientSocket = serverSocket.accept(); // Wait for client
                        networkManager.acceptConnection(clientSocket);
                    } // ServerSocket auto-closes
                    
                    SwingUtilities.invokeLater(() -> {
                        logMessage("Opponent connected! Starting game...");
                        startGame();
                    });
                    
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, 
                            "Failed to start server: " + e.getMessage(), 
                            "Connection Error", 
                            JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    });
                }
            }).start();
            
        } else {
            // Client: Ask for host IP and connect
            String hostInput = JOptionPane.showInputDialog(this, 
                "Enter host address (IP:PORT or just IP for default port 5000):\n" +
                "Examples:\n" +
                "  localhost\n" +
                "  192.168.1.100\n" +
                "  0.tcp.ngrok.io:12345", 
                "localhost");
            
            if (hostInput == null || hostInput.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No address provided. Exiting.");
                System.exit(0);
            }
            
            // Parse IP and port
            String hostIP;
            int port = PORT; // Default
            
            if (hostInput.contains(":")) {
                String[] parts = hostInput.split(":");
                hostIP = parts[0].trim();
                try {
                    port = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid port number. Using default port " + PORT);
                }
            } else {
                hostIP = hostInput.trim();
            }
            
            final String finalHost = hostIP;
            final int finalPort = port;
            
            new Thread(() -> {
                try {
                    logMessage("Connecting to host at " + finalHost + ":" + finalPort + "...");
                    networkManager.connectToServer(finalHost, finalPort);
                    
                    SwingUtilities.invokeLater(() -> {
                        logMessage("Connected to host! Starting game...");
                        startGame();
                    });
                    
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, 
                            "Failed to connect to host: " + e.getMessage(), 
                            "Connection Error", 
                            JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    });
                }
            }).start();
        }
    }
    
    /**
     * Start the game after connection is established
     */
    private void startGame() {
        gameStarted = true;
        networkManager.sendReady();
        updateStatus();
        
        // Enable enemy board if it's our turn (host goes first)
        if (isMyTurn) {
            enemyBoardPanel.setInteractive(true);
        }
        
        logMessage("═══════════════════════════════════════");
        logMessage("GAME START!");
        logMessage(isMyTurn ? "It's your turn! Fire at the enemy board." : 
                             "Opponent's turn. Please wait...");
    }
    
    /**
     * GAME LOGIC: Handle clicks on enemy board (firing shots)
     */
    private void onEnemyBoardClicked(int row, int col) {
        // Validate turn
        if (!gameStarted) {
            logMessage("⚠ Wait for opponent to connect!");
            return;
        }
        
        if (!isMyTurn) {
            logMessage("⚠ Not your turn!");
            return;
        }
        
        // Check if already attacked
        Board.CellState state = enemyBoard.getCellState(row, col);
        if (state == Board.CellState.HIT || state == Board.CellState.MISS || 
            state == Board.CellState.DESTROYED) {
            logMessage("⚠ Already attacked this position!");
            return;
        }
        
        // Store the shot coordinates for when we get the result
        lastShotRow = row;
        lastShotCol = col;
        
        // Send the shot to opponent
        networkManager.sendShot(row, col);
        logMessage("➤ You fired at " + coordinateToString(row, col));
        
        // Lock the board until opponent responds
        enemyBoardPanel.setInteractive(false);
    }
    
    /**
     * NETWORK PROTOCOL: Handle incoming messages
     * 
     * This method processes all messages received from the opponent.
     * It implements our custom protocol (see NetworkManager.java for details).
     */
    private void handleNetworkMessage(String message) {
        String[] parts = message.split(":");
        String command = parts[0];
        
        switch (command) {
            case "SHOT" -> handleIncomingShot(parts[1]);
            case "RESULT" -> handleShotResult(parts);
            case "GAME_OVER" -> handleGameOver(parts[1]);
            case "READY" -> {
                // Opponent is ready
            }
            default -> logMessage("⚠ Unknown message: " + message);
        }
    }
    
    /**
     * Handle an incoming shot from opponent
     * 
     * Protocol: "SHOT:row,col"
     */
    private void handleIncomingShot(String coordinates) {
        String[] coords = coordinates.split(",");
        int row = Integer.parseInt(coords[0]);
        int col = Integer.parseInt(coords[1]);
        
        logMessage("➤ Opponent fired at " + coordinateToString(row, col));
        
        // Process the attack on my board
        boolean isHit = myBoard.attack(row, col);
        
        // Check if a ship was destroyed
        Ship hitShip = myBoard.getShipAt(row, col);
        String destroyedShipName = null;
        
        if (hitShip != null && hitShip.isDestroyed()) {
            destroyedShipName = hitShip.getType().getDisplayName();
            logMessage("💥 Your " + destroyedShipName + " was destroyed!");
        } else if (isHit) {
            logMessage("💥 Enemy HIT your ship!");
        } else {
            logMessage("💧 Enemy missed!");
        }
        
        // Send result back
        networkManager.sendShotResult(isHit, destroyedShipName);
        
        // Repaint my board
        myBoardPanel.repaint();
        
        // Check if I lost
        if (myBoard.allShipsDestroyed()) {
            networkManager.sendGameOver(false); // I lost
            showGameOver(false);
        } else {
            // My turn now
            isMyTurn = true;
            updateStatus();
            enemyBoardPanel.setInteractive(true);
            logMessage("═══════════════════════════════════════");
            logMessage("Your turn! Fire at the enemy board.");
        }
    }
    
    // Store last shot coordinates
    private int lastShotRow = -1;
    private int lastShotCol = -1;
    
    /**
     * Handle the result of my shot
     * 
     * Protocol: "RESULT:HIT" or "RESULT:MISS" or "RESULT:DESTROYED:ShipName"
     */
    private void handleShotResult(String[] parts) {
        String result = parts[1];
        
        // Update enemy board based on result
        if (lastShotRow >= 0 && lastShotCol >= 0) {
            if (result.equals("DESTROYED") && parts.length > 2) {
                String shipName = parts[2];
                logMessage("🎯 DESTROYED enemy " + shipName + "!");
                // Mark as hit on enemy board
                enemyBoard.markHit(lastShotRow, lastShotCol);
            } else if (result.equals("HIT")) {
                logMessage("🎯 HIT!");
                enemyBoard.markHit(lastShotRow, lastShotCol);
            } else {
                logMessage("💧 MISS!");
                enemyBoard.markMiss(lastShotRow, lastShotCol);
            }
            
            enemyBoardPanel.repaint();
        }
        
        // Opponent's turn now
        isMyTurn = false;
        updateStatus();
        logMessage("═══════════════════════════════════════");
        logMessage("Opponent's turn. Please wait...");
    }
    
    /**
     * Handle game over message
     * 
     * Protocol: "GAME_OVER:WIN" or "GAME_OVER:LOSE"
     */
    private void handleGameOver(String result) {
        boolean opponentWon = result.equals("WIN");
        showGameOver(!opponentWon);
    }
    
    /**
     * Show game over dialog
     * 
     * @param didWin True if this player won
     */
    private void showGameOver(boolean didWin) {
        String message = didWin ? 
            "🎉 VICTORY! You destroyed all enemy ships!" : 
            "💀 DEFEAT! All your ships were destroyed!";
        
        logMessage("═══════════════════════════════════════");
        logMessage("GAME OVER!");
        logMessage(message);
        
        int choice = JOptionPane.showOptionDialog(this,
            message + "\n\nPlay again?",
            "Game Over",
            JOptionPane.YES_NO_OPTION,
            didWin ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
            null,
            new String[]{"New Game", "Quit"},
            "New Game");
        
        if (choice == 0) {
            // Restart
            dispose();
            showConnectionDialog();
        } else {
            // Quit
            System.exit(0);
        }
    }
    
    /**
     * Handle network disconnection
     */
    private void handleDisconnect() {
        JOptionPane.showMessageDialog(this,
            "Connection lost! Opponent disconnected.",
            "Connection Error",
            JOptionPane.ERROR_MESSAGE);
        System.exit(0);
    }
    
    /**
     * Update the status bar based on current turn
     */
    private void updateStatus() {
        if (isMyTurn) {
            statusLabel.setText("YOUR TURN - Click enemy board to fire!");
            statusLabel.setBackground(new Color(76, 175, 80)); // Green
        } else {
            statusLabel.setText("ENEMY TURN - Please wait...");
            statusLabel.setBackground(new Color(244, 67, 54)); // Red
        }
        statusLabel.setForeground(Color.WHITE);
    }
    
    /**
     * Add a message to the game log
     */
    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            gameLog.append(message + "\n");
            gameLog.setCaretPosition(gameLog.getDocument().getLength());
        });
    }
    
    /**
     * Convert coordinates to chess-like notation (A1, B2, etc.)
     */
    private String coordinateToString(int row, int col) {
        char letter = (char) ('A' + col);
        return letter + String.valueOf(row + 1);
    }
    
    /**
     * ENTRY POINT: Show connection dialog first
     */
    private static void showConnectionDialog() {
        JDialog dialog = new JDialog((Frame) null, "Battleship - Connection", true);
        dialog.setLayout(new BorderLayout(20, 20));
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(null);
        
        JLabel titleLabel = new JLabel("Welcome to Battleship!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        dialog.add(titleLabel, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JButton hostButton = new JButton("Host Game (Start Server)");
        hostButton.setFont(new Font("Arial", Font.BOLD, 16));
        hostButton.addActionListener(e -> {
            dialog.dispose();
            BattleshipGame game = new BattleshipGame(true);
            game.setVisible(true);
        });
        
        JButton joinButton = new JButton("Join Game (Connect to Host)");
        joinButton.setFont(new Font("Arial", Font.BOLD, 16));
        joinButton.addActionListener(e -> {
            dialog.dispose();
            BattleshipGame game = new BattleshipGame(false);
            game.setVisible(true);
        });
        
        buttonPanel.add(hostButton);
        buttonPanel.add(joinButton);
        dialog.add(buttonPanel, BorderLayout.CENTER);
        
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
    }
    
    /**
     * MAIN METHOD: Application entry point
     */
    public static void main(String[] args) {
        // Set look and feel to system default for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            // Ignore and use default look and feel
        }
        
        // Launch connection dialog on Event Dispatch Thread
        SwingUtilities.invokeLater(BattleshipGame::showConnectionDialog);
    }
}
