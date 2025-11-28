import java.io.*;
import java.net.*;
import java.util.function.Consumer;

/**
 * NetworkManager.java - Controller Class
 * 
 * Handles all network communication using Java Sockets.
 * This class abstracts away the complexity of socket programming.
 * 
 * ARCHITECTURE DECISION: Why separate this into its own class?
 * - Separation of Concerns: GUI code doesn't need to know about sockets
 * - Testability: Can test network logic independently
 * - Threading: Network I/O runs on a separate thread to prevent GUI freezing
 * 
 * PROTOCOL DESIGN:
 * We use simple text-based commands for clarity and debugging.
 * Example commands:
 * - "SHOT:3,4" = Player fired at row 3, column 4
 * - "RESULT:HIT" = The shot was a hit
 * - "RESULT:MISS" = The shot was a miss
 * - "RESULT:DESTROYED:Carrier" = Ship was destroyed
 * - "GAME_OVER:WIN" = You won the game
 * - "GAME_OVER:LOSE" = You lost the game
 * - "READY" = Player is ready to start
 * 
 * Why text protocol instead of serialized objects?
 * - Easy to debug (you can print messages to console)
 * - Language agnostic (could write a Python client if needed)
 * - No serialization versioning issues
 * - You can see the "conversation" between client and server
 * 
 * @author Senior Java Software Architect
 * @version 1.0
 */
public class NetworkManager {
    
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private Thread listenerThread;
    private boolean isConnected;
    
    // Callback for receiving messages (functional interface for clean code)
    private Consumer<String> messageHandler;
    
    // Callback for handling disconnections
    private Runnable disconnectHandler;
    
    /**
     * Constructor
     */
    public NetworkManager() {
        this.isConnected = false;
    }
    
    /**
     * NETWORK SETUP: Connect to a server as a client
     * 
     * This method establishes a socket connection to the specified host and port.
     * It sets up input/output streams for communication.
     * 
     * @param host IP address or hostname (e.g., "localhost" or "192.168.1.100")
     * @param port Port number (e.g., 5000)
     * @throws IOException if connection fails
     */
    public void connectToServer(String host, int port) throws IOException {
        // Create socket connection to server
        socket = new Socket(host, port);
        
        // Setup input/output streams
        setupStreams();
        
        // Start listening for incoming messages on a separate thread
        startListening();
        
        isConnected = true;
        
        System.out.println("[NetworkManager] Connected to server at " + host + ":" + port);
    }
    
    /**
     * NETWORK SETUP: Accept a client connection (for the server side)
     * 
     * This method is called by the host/server to accept an incoming connection.
     * 
     * @param clientSocket The socket from ServerSocket.accept()
     * @throws IOException if setup fails
     */
    public void acceptConnection(Socket clientSocket) throws IOException {
        this.socket = clientSocket;
        
        // Setup input/output streams
        setupStreams();
        
        // Start listening for incoming messages on a separate thread
        startListening();
        
        isConnected = true;
        
        System.out.println("[NetworkManager] Accepted client connection from " + 
                          clientSocket.getInetAddress().getHostAddress());
    }
    
    /**
     * Initialize input and output streams for the socket
     * 
     * TECHNICAL NOTE:
     * - BufferedReader for efficient text reading (reads line by line)
     * - PrintWriter for easy text writing (with auto-flush enabled)
     */
    private void setupStreams() throws IOException {
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        output = new PrintWriter(socket.getOutputStream(), true); // true = auto-flush
    }
    
    /**
     * THREADING: Start a background thread to listen for incoming messages
     * 
     * WHY USE A SEPARATE THREAD?
     * - input.readLine() is BLOCKING (waits until data arrives)
     * - If we called this on the main GUI thread, the entire UI would freeze
     * - By using a separate thread, the GUI remains responsive
     * 
     * IMPORTANT: This is a daemon thread, so it won't prevent JVM shutdown
     */
    private void startListening() {
        listenerThread = new Thread(() -> {
            try {
                String message;
                
                // Keep reading messages until connection closes
                while (isConnected && (message = input.readLine()) != null) {
                    System.out.println("[NetworkManager] Received: " + message);
                    
                    // Notify the message handler (usually the main game class)
                    if (messageHandler != null) {
                        // Use SwingUtilities to update GUI safely from this thread
                        final String msg = message;
                        javax.swing.SwingUtilities.invokeLater(() -> messageHandler.accept(msg));
                    }
                }
                
                // If we exit the loop, connection was closed
                handleDisconnect();
                
            } catch (IOException e) {
                if (isConnected) {
                    System.err.println("[NetworkManager] Connection error: " + e.getMessage());
                    handleDisconnect();
                }
            }
        });
        
        listenerThread.setDaemon(true); // Don't prevent JVM shutdown
        listenerThread.start();
    }
    
    /**
     * NETWORK COMMUNICATION: Send a message to the other player
     * 
     * This method is thread-safe thanks to PrintWriter's internal synchronization.
     * 
     * @param message The message to send (will be sent as a line of text)
     */
    public void sendMessage(String message) {
        if (isConnected && output != null) {
            output.println(message);
            System.out.println("[NetworkManager] Sent: " + message);
        } else {
            System.err.println("[NetworkManager] Cannot send message - not connected");
        }
    }
    
    /**
     * PROTOCOL HELPER: Send a shot command
     * 
     * Format: "SHOT:row,col"
     * 
     * @param row Row coordinate (0-9)
     * @param col Column coordinate (0-9)
     */
    public void sendShot(int row, int col) {
        sendMessage("SHOT:" + row + "," + col);
    }
    
    /**
     * PROTOCOL HELPER: Send a shot result
     * 
     * Format: "RESULT:HIT" or "RESULT:MISS" or "RESULT:DESTROYED:ShipName"
     * 
     * @param isHit Was it a hit?
     * @param destroyedShipName Name of destroyed ship (null if not destroyed)
     */
    public void sendShotResult(boolean isHit, String destroyedShipName) {
        if (destroyedShipName != null) {
            sendMessage("RESULT:DESTROYED:" + destroyedShipName);
        } else if (isHit) {
            sendMessage("RESULT:HIT");
        } else {
            sendMessage("RESULT:MISS");
        }
    }
    
    /**
     * PROTOCOL HELPER: Send game over message
     * 
     * Format: "GAME_OVER:WIN" or "GAME_OVER:LOSE"
     * 
     * @param didWin Did this player win?
     */
    public void sendGameOver(boolean didWin) {
        sendMessage("GAME_OVER:" + (didWin ? "WIN" : "LOSE"));
    }
    
    /**
     * PROTOCOL HELPER: Send ready signal
     * 
     * Format: "READY"
     */
    public void sendReady() {
        sendMessage("READY");
    }
    
    /**
     * Set the callback for incoming messages
     * 
     * DESIGN PATTERN: Observer pattern (callback style)
     * The game class registers itself to be notified of messages.
     * 
     * @param handler Function that handles incoming messages
     */
    public void setMessageHandler(Consumer<String> handler) {
        this.messageHandler = handler;
    }
    
    /**
     * Set the callback for disconnection events
     * 
     * @param handler Function to call when connection is lost
     */
    public void setDisconnectHandler(Runnable handler) {
        this.disconnectHandler = handler;
    }
    
    /**
     * Handle disconnection (called when connection is lost)
     */
    private void handleDisconnect() {
        if (isConnected) {
            isConnected = false;
            System.out.println("[NetworkManager] Connection closed");
            
            if (disconnectHandler != null) {
                javax.swing.SwingUtilities.invokeLater(disconnectHandler);
            }
        }
    }
    
    /**
     * Close the connection and cleanup resources
     */
    public void disconnect() {
        isConnected = false;
        
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("[NetworkManager] Error closing connection: " + e.getMessage());
        }
        
        System.out.println("[NetworkManager] Disconnected");
    }
    
    /**
     * Check if currently connected
     * 
     * @return true if connected
     */
    public boolean isConnected() {
        return isConnected && socket != null && !socket.isClosed();
    }
}
