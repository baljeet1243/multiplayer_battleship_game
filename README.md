# 🚢 Professional Battleship Game

A fully-featured, networked Battleship game built with Java Swing and Socket programming.

## 📋 Project Overview

This is a professional, multiplayer Battleship game that demonstrates clean code architecture, MVC design pattern, and network programming fundamentals.

### ✨ Features

- **Beautiful Custom UI**: Hand-drawn grid using `paintComponent()` instead of basic buttons
- **Networked Multiplayer**: Play over LAN or Internet using Java Sockets
- **Turn-Based Gameplay**: Visual feedback showing whose turn it is
- **Real-Time Game Log**: Scrolling text log showing all game events
- **Automatic Ship Placement**: Ships are randomly placed at game start
- **Professional Graphics**: Color-coded cells (Navy Blue water, Orange hits, White misses)
- **Clean Architecture**: Follows MVC pattern with clear separation of concerns

## 🏗️ Architecture

This project follows the **Model-View-Controller (MVC)** design pattern:

### Model (Game Logic - No GUI)
- **`Ship.java`**: Represents a single ship with type, size, health, and position
- **`Board.java`**: Manages the 10x10 grid, ship placement, and attack logic

### View (User Interface - No Logic)
- **`GamePanel.java`**: Custom Swing component that renders the board using `Graphics2D`

### Controller (Network Communication)
- **`NetworkManager.java`**: Handles Socket connections, message protocol, and threading

### Main Entry Point
- **`BattleshipGame.java`**: Orchestrates everything, handles game flow and user interaction

## 🎮 How to Run

### Option 1: Using VS Code (Recommended for Beginners)

1. **Open the project** in VS Code
2. **Open `BattleshipGame.java`**
3. **Click the "Run" button** (▶️) in the top right corner
4. **Follow the prompts**:
   - Click "Host Game" to start a server
   - OR click "Join Game" to connect to a host

### Option 2: Using Command Line

```bash
# Navigate to the src directory
cd /home/mihneai/Desktop/UBB/java/battleships/src

# Compile all Java files
javac *.java

# Run the game
java BattleshipGame
```

## 🌐 Playing with a Friend

### Playing Locally (Same Computer)
1. Run the game **twice** (two separate windows)
2. In the first window: Click **"Host Game"**
3. In the second window: Click **"Join Game"** and enter `localhost`

### Playing Over LAN (Local Network)
1. **Host**: Click "Host Game" and note your local IP address (shown in game log)
2. **Client**: Click "Join Game" and enter the host's IP address

### Playing Over Internet
1. **Host**: You need to port forward port `5000` on your router
   - OR use a tunneling service like [ngrok](https://ngrok.com/) or [Hamachi](https://www.vpn.net/)
2. **Host**: Find your public IP (Google "what is my ip")
3. **Client**: Enter the host's public IP address

**Pro Tip**: For easy internet play without port forwarding, use **ngrok**:
```bash
# Host runs this after starting the game:
ngrok tcp 5000

# Share the ngrok address (e.g., 0.tcp.ngrok.io:12345) with your friend
```

## 🎯 Gameplay Rules

### Ships (Standard Battleship Rules)
- **Carrier**: 5 cells
- **Battleship**: 4 cells
- **Cruiser**: 3 cells
- **Submarine**: 3 cells
- **Destroyer**: 2 cells

### How to Play
1. Ships are automatically placed randomly at game start
2. Host goes first
3. Click on the **Enemy Waters** grid to fire a shot
4. Wait for your opponent's turn
5. First player to destroy all enemy ships wins!

### Visual Indicators
- **Navy Blue** 🟦 = Empty water
- **Dark Grey** ⬛ = Your ships (only visible on "My Fleet" board)
- **Orange with Red X** 🟧❌ = Hit
- **Light Grey with Dot** ⬜⚪ = Miss
- **Dark Red with X** 🟥❌ = Destroyed ship

## 📡 Network Protocol

The game uses a simple text-based protocol for easy debugging:

```
SHOT:row,col              - Player fired at coordinates
RESULT:HIT                - Shot was a hit
RESULT:MISS               - Shot was a miss
RESULT:DESTROYED:ShipName - Ship was completely destroyed
GAME_OVER:WIN             - Player won the game
GAME_OVER:LOSE            - Player lost the game
READY                     - Player is ready to start
```

### Why Text Protocol?
- ✅ Easy to debug (just print messages to console)
- ✅ Human-readable
- ✅ Language-agnostic (could build a Python client)
- ✅ No serialization issues
- ✅ You can "see" the network conversation

## 🧪 Code Highlights

### Custom Graphics (Professional Approach)
Instead of using 100 JButtons (beginner approach), we use **custom painting**:

```java
@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;
    // Draw grid with custom colors and effects
}
```

**Benefits**:
- Better performance (1 component vs 100)
- Smoother animations
- Professional appearance
- Easy to add visual effects

### Threading for Network I/O
Network operations run on a **separate thread** to prevent GUI freezing:

```java
listenerThread = new Thread(() -> {
    while (isConnected && (message = input.readLine()) != null) {
        // Handle message on background thread
        SwingUtilities.invokeLater(() -> updateGUI(message));
    }
});
```

**Why?**
- `input.readLine()` is BLOCKING
- Would freeze the entire UI if run on main thread
- Background thread keeps UI responsive

### MVC Separation
Each component has a **single responsibility**:
- `Board.java` knows nothing about GUI → Easy to test
- `GamePanel.java` knows nothing about game rules → Easy to redesign
- `NetworkManager.java` abstracts socket complexity → Easy to switch protocols

## 🐛 Troubleshooting

### "Connection refused" error
- **Host**: Make sure you clicked "Host Game" first
- **Client**: Verify the IP address is correct
- **Firewall**: Temporarily disable firewall or allow Java through it

### "Address already in use" error
- Port 5000 is already occupied
- Close other instances of the game
- Or change `PORT` constant in `BattleshipGame.java`

### Game won't start / Black window
- Make sure you have Java 8 or higher installed
- Check for compilation errors in VS Code
- Try running from command line to see error messages

### Can't play over internet
- Port forwarding required on host's router
- Or use a tunneling service (ngrok, Hamachi, Radmin VPN)
- Some ISPs block incoming connections

## 📚 Learning Points

This project demonstrates:
- ✅ **MVC Architecture**: Clean separation of concerns
- ✅ **Socket Programming**: Client-Server communication
- ✅ **Multi-Threading**: Background network I/O
- ✅ **Custom Swing Components**: Professional UI with `paintComponent()`
- ✅ **Event-Driven Programming**: Callbacks and listeners
- ✅ **Protocol Design**: Simple text-based communication
- ✅ **Game State Management**: Turn-based logic
- ✅ **Error Handling**: Network disconnections and invalid inputs

## 🎓 For Beginners

### Key Concepts Explained

**What is a Socket?**
Think of it as a phone line between two computers. One computer "calls" (connects) and the other "answers" (accepts).

**What is a Thread?**
A separate "worker" that runs code in parallel. Like having two people work on different tasks at the same time.

**What is MVC?**
A way to organize code:
- **Model** = Data and rules
- **View** = What you see
- **Controller** = Connects Model and View

**Why use paintComponent() instead of buttons?**
- 100 JButtons = 100 objects in memory = slow
- 1 JPanel with custom painting = 1 object = fast and beautiful

## 🚀 Future Enhancements

Potential features to add:
- [ ] Manual ship placement (drag and drop)
- [ ] Animation effects for explosions
- [ ] Sound effects
- [ ] Chat feature
- [ ] Player statistics tracking
- [ ] AI opponent mode
- [ ] Multiple game rooms on one server

## 📄 File Structure

```
battleships/
├── src/
│   ├── Ship.java           # Model: Ship data
│   ├── Board.java          # Model: Game board logic
│   ├── GamePanel.java      # View: Custom board rendering
│   ├── NetworkManager.java # Controller: Socket communication
│   └── BattleshipGame.java # Main: Application entry point
└── README.md               # This file
```

## 👨‍💻 Author

Built by a Senior Java Software Architect as a teaching example for clean code and professional development practices.

## 📝 License

This is an educational project. Feel free to use, modify, and learn from it!

---

**Happy Sailing! ⚓**
