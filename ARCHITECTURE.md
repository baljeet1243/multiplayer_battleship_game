# 🏗️ Architecture Diagram

## System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    BATTLESHIP GAME                          │
│                   (MVC Architecture)                        │
└─────────────────────────────────────────────────────────────┘

┌──────────────────┐         ┌──────────────────┐
│   PLAYER 1       │         │   PLAYER 2       │
│   (Host)         │         │   (Client)       │
└────────┬─────────┘         └────────┬─────────┘
         │                            │
         │  Java Socket Connection    │
         │  (Port 5000)               │
         │                            │
         └────────────┬───────────────┘
                      │
         ┌────────────▼──────────────┐
         │   NETWORK PROTOCOL        │
         │   (Text-based messages)   │
         │                           │
         │  SHOT:3,4                 │
         │  RESULT:HIT               │
         │  GAME_OVER:WIN            │
         └───────────────────────────┘
```

## MVC Pattern Implementation

```
┌─────────────────────────────────────────────────────────────┐
│                         MODEL                               │
│                    (Game Logic - Pure Java)                 │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌──────────────┐                  ┌──────────────┐        │
│  │  Ship.java   │                  │  Board.java  │        │
│  ├──────────────┤                  ├──────────────┤        │
│  │ - type       │                  │ - 10x10 grid │        │
│  │ - size       │                  │ - ships[]    │        │
│  │ - health     │◄─────contains────┤ - attack()   │        │
│  │ - position   │                  │ - markHit()  │        │
│  │ - hit()      │                  │ - markMiss() │        │
│  └──────────────┘                  └──────────────┘        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
                           │
                           │ Uses
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                         VIEW                                │
│                  (User Interface - Swing)                   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌────────────────────────────────────────────┐            │
│  │         GamePanel.java                     │            │
│  ├────────────────────────────────────────────┤            │
│  │ - paintComponent(Graphics g)               │            │
│  │   ↳ Draws 10x10 grid                       │            │
│  │   ↳ Colors: Blue, Grey, Orange, White      │            │
│  │   ↳ Hover effects                          │            │
│  │ - Mouse listeners (click, hover)           │            │
│  │ - NO game logic (pure visualization)       │            │
│  └────────────────────────────────────────────┘            │
│                                                             │
└─────────────────────────────────────────────────────────────┘
                           │
                           │ Displays
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      CONTROLLER                             │
│                  (Network Communication)                    │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌────────────────────────────────────────────┐            │
│  │      NetworkManager.java                   │            │
│  ├────────────────────────────────────────────┤            │
│  │ - Socket socket                            │            │
│  │ - BufferedReader input                     │            │
│  │ - PrintWriter output                       │            │
│  │ - Thread listenerThread                    │            │
│  │                                            │            │
│  │ Methods:                                   │            │
│  │ - connectToServer(host, port)             │            │
│  │ - acceptConnection(socket)                │            │
│  │ - sendMessage(String)                     │            │
│  │ - sendShot(row, col)                      │            │
│  │ - sendShotResult(isHit, shipName)         │            │
│  │                                            │            │
│  │ Background Thread:                         │            │
│  │ ┌────────────────────────────┐            │            │
│  │ │ while (connected) {        │            │            │
│  │ │   message = input.readLine()│           │            │
│  │ │   notify GUI (thread-safe)  │           │            │
│  │ │ }                           │            │            │
│  │ └────────────────────────────┘            │            │
│  └────────────────────────────────────────────┘            │
│                                                             │
└─────────────────────────────────────────────────────────────┘
                           │
                           │ Coordinates
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    MAIN ORCHESTRATOR                        │
│                  (Ties Everything Together)                 │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌────────────────────────────────────────────┐            │
│  │      BattleshipGame.java                   │            │
│  ├────────────────────────────────────────────┤            │
│  │                                            │            │
│  │  Components:                               │            │
│  │  - Board myBoard                           │            │
│  │  - Board enemyBoard                        │            │
│  │  - GamePanel myBoardPanel                  │            │
│  │  - GamePanel enemyBoardPanel               │            │
│  │  - NetworkManager networkManager           │            │
│  │  - JTextArea gameLog                       │            │
│  │  - JLabel statusLabel                      │            │
│  │                                            │            │
│  │  Responsibilities:                         │            │
│  │  1. Show connection dialog                 │            │
│  │  2. Initialize network connection          │            │
│  │  3. Handle user clicks                     │            │
│  │  4. Process network messages               │            │
│  │  5. Update UI (turn status, log)           │            │
│  │  6. Detect game over                       │            │
│  │                                            │            │
│  │  Event Flow:                               │            │
│  │  User clicks → onEnemyBoardClicked()       │            │
│  │             → networkManager.sendShot()    │            │
│  │             → wait for response            │            │
│  │                                            │            │
│  │  Network msg → handleNetworkMessage()      │            │
│  │             → update boards                │            │
│  │             → refresh UI                   │            │
│  └────────────────────────────────────────────┘            │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## Threading Model

```
┌────────────────────────────────────────────────────────────┐
│                    MAIN THREAD                             │
│                   (GUI / Event Dispatch Thread)            │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  Responsibilities:                                         │
│  - Render UI (paintComponent)                              │
│  - Handle button clicks                                    │
│  - Update labels, text areas                               │
│  - Show dialogs                                            │
│                                                            │
│  ⚠️ NEVER do blocking operations here!                     │
│     (would freeze the entire UI)                           │
│                                                            │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      │ Creates
                      │
         ┌────────────▼──────────────┐
         │   NETWORK LISTENER THREAD │
         │   (Background Thread)     │
         ├───────────────────────────┤
         │                           │
         │  while (connected) {      │
         │    String msg =           │
         │      input.readLine();    │ ← BLOCKING call
         │                           │   (waits for data)
         │    // Got a message!      │
         │    SwingUtilities         │
         │      .invokeLater(() -> { │
         │        updateGUI(msg);    │ ← Thread-safe
         │      });                  │   GUI update
         │  }                        │
         │                           │
         └───────────────────────────┘

         Why separate threads?
         ────────────────────────
         ❌ Single thread: UI freezes while waiting for network
         ✅ Two threads:  UI responsive, network waits in background
```

## Network Protocol Flow

```
HOST (Player 1)                          CLIENT (Player 2)
─────────────                            ─────────────

[Start Server]
Listen on port 5000...
                                         [Connect to Host]
                                         Connect to IP:5000
        ◄────── TCP Connection ──────►
[Accept connection]                      [Connected!]

"READY" ──────────────────────────────► 
                                        "READY"
        ◄──────────────────────────────
[Both ready - Start game]                [Both ready - Start game]

Host goes first
[Click enemy board at B3]
"SHOT:2,1" ────────────────────────────►
                                         [Process attack on my board]
                                         [Hit? Miss? Destroyed?]
                                         "RESULT:HIT"
        ◄──────────────────────────────
[Mark hit on enemy board]
[Opponent's turn]
                                         [Click enemy board at C5]
                                         "SHOT:4,2"
        ◄──────────────────────────────
[Process attack on my board]
[Ship destroyed!]
"RESULT:DESTROYED:Destroyer" ──────────►
                                         [Mark hit, log destroyed ship]
                                         [My turn again...]

... game continues ...

[All my ships destroyed]
"GAME_OVER:LOSE" ──────────────────────►
                                         "GAME_OVER:WIN"
        ◄──────────────────────────────
[Show "You Lost" dialog]                 [Show "You Won" dialog]
```

## Key Design Decisions

### 1. Why MVC Pattern?
- **Testability**: Can test Board logic without GUI
- **Maintainability**: Change UI without touching game rules
- **Reusability**: Could build a different UI (JavaFX, web) using same Model

### 2. Why Custom paintComponent() Instead of JButtons?
- **Performance**: 1 component vs 100 objects
- **Appearance**: Pixel-perfect control over rendering
- **Flexibility**: Easy to add animations, effects
- **Professional**: Industry standard for game graphics

### 3. Why Text Protocol Instead of Object Serialization?
- **Debugging**: Can print messages and see what's happening
- **Simplicity**: No version compatibility issues
- **Transparency**: Anyone can read the "conversation"
- **Learning**: Easy to understand for beginners

### 4. Why Separate Network Thread?
- **Responsiveness**: GUI never freezes
- **Necessity**: input.readLine() is BLOCKING
- **Best Practice**: Always separate I/O from GUI

### 5. Why Random Ship Placement?
- **Simplicity**: Manual placement is complex (drag-drop, rotation, validation)
- **Playability**: Get into the game immediately
- **Focus**: Project focuses on networking, not ship placement UI

## File Dependencies

```
BattleshipGame.java (Main)
    ├── depends on → Board.java
    ├── depends on → GamePanel.java
    ├── depends on → NetworkManager.java
    └── creates → GUI window

GamePanel.java (View)
    └── depends on → Board.java (reads state only)

Board.java (Model)
    └── depends on → Ship.java

NetworkManager.java (Controller)
    └── depends on → java.net.Socket (Java standard library)

Ship.java (Model)
    └── no dependencies (pure data class)
```

## Package Structure (If Extended)

For a larger project, you might organize like this:

```
com.battleship.
├── model/
│   ├── Ship.java
│   ├── Board.java
│   └── CellState.java
├── view/
│   ├── GamePanel.java
│   └── ConnectionDialog.java
├── controller/
│   ├── NetworkManager.java
│   └── GameController.java
├── network/
│   ├── Protocol.java
│   └── MessageHandler.java
└── BattleshipGame.java (main entry)
```

---

**This architecture demonstrates professional software engineering principles while remaining accessible to beginners!** 🎓
