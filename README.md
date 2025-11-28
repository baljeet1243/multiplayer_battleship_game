#  Battleship Game

A fully-featured, networked Battleship game built with Java Swing and Socket programming.

## How to Run

### Option 1: Using VS Code (Recommended for Beginners)

1. **Open the project** in VS Code
2. **Open `BattleshipGame.java`**
3. **Click the "Run" button**in the top right corner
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
3. **Client**: Enter the host's public IP address`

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
## 📝 License

This is an educational project. Feel free to use, modify, and learn from it!

---

**Happy Sailing! ⚓**
