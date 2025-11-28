# 🚀 Quick Start Guide

## For Complete Beginners

### Step 1: Open in VS Code
1. Open VS Code
2. Click **File → Open Folder**
3. Navigate to `/home/mihneai/Desktop/UBB/java/battleships`
4. Click **Select Folder**

### Step 2: Run the Game
1. In the Explorer panel (left side), expand the `src` folder
2. Click on **`BattleshipGame.java`**
3. Look for the **Run** button (▶️) in the top right corner
4. Click it!

### Step 3: Play Locally (Testing)

**First Window (Host):**
1. When the welcome dialog appears, click **"Host Game (Start Server)"**
2. The game will show "Waiting for opponent..."
3. Your IP address will be displayed in the game log

**Second Window (Client):**
1. Run `BattleshipGame.java` **again** (this opens a second window)
2. Click **"Join Game (Connect to Host)"**
3. When asked for IP, type: `localhost`
4. Click OK

**Now you're playing with yourself (for testing)!** 🎮

### Step 4: Play with a Friend (Same Room)

**Friend 1 (Host):**
1. Run the game and click **"Host Game"**
2. Look at the game log - it shows your IP address (like `192.168.1.100`)
3. Tell this IP to your friend

**Friend 2 (Client):**
1. Run the game and click **"Join Game"**
2. Enter your friend's IP address
3. Click OK

**You're now playing together!** 🎉

## 🎮 How to Play

### The Game Window
```
┌─────────────────────────────────────┐
│    YOUR TURN - Click enemy board    │ ← Status Bar (Green = Your turn, Red = Wait)
├──────────────────┬──────────────────┤
│    My Fleet      │   Enemy Waters   │
│  (Your ships)    │   (Attack here)  │ ← Click the RIGHT board to attack!
│                  │                  │
├──────────────────┴──────────────────┤
│  Game Log (shows all events)        │ ← Read this for feedback
└─────────────────────────────────────┘
```

### Your Mission
- Click cells on the **Enemy Waters** board (right side)
- Try to hit all enemy ships
- Watch the game log for results
- First to sink all enemy ships wins!

### Color Guide
- 🟦 **Navy Blue** = Water (not attacked yet)
- ⬛ **Dark Grey** = Your ships (only visible on YOUR board)
- 🟧 **Orange + Red X** = Hit! You hit a ship
- ⬜ **Light Grey + Dot** = Miss! Nothing there
- 🟥 **Dark Red + X** = Destroyed! Ship is sunk

### Game Flow
1. Ships are placed automatically (random)
2. Host goes first
3. Click to shoot
4. Wait for opponent's turn
5. Repeat until someone wins!

## 🐛 Troubleshooting

### "No Run button?"
- Make sure you have Java installed
- Install the "Extension Pack for Java" in VS Code
  - Click Extensions (📦) on the left
  - Search for "Extension Pack for Java"
  - Click Install

### "Connection refused"
- The host must click "Host Game" FIRST
- The client must wait for "Waiting for opponent..." message
- Check the IP address is correct
- Try `localhost` if on the same computer

### "Can I play over internet?"
Yes, but it's harder:
1. The host needs to **port forward** port 5000 on their router
2. Or use a tool like [Hamachi](https://www.vpn.net/) (creates a virtual LAN)
3. Or use [ngrok](https://ngrok.com/) (free tunneling service)

For beginners: **Stick to localhost or same Wi-Fi network first!**

## 📝 Command Line Alternative

If the Run button doesn't work, try this:

```bash
# Open terminal (Ctrl + `)
cd src

# Compile all files
javac *.java

# Run the game
java BattleshipGame
```

## 🎓 Understanding the Code

Want to learn how it works? Read the code in this order:

1. **`Ship.java`** - Start here! Simple data class
2. **`Board.java`** - Game rules and logic
3. **`GamePanel.java`** - How the grid is drawn
4. **`NetworkManager.java`** - Network communication
5. **`BattleshipGame.java`** - Ties everything together

Each file has detailed comments explaining what it does!

## 💡 Tips for Explaining to Your Friend

**"How does the networking work?"**
- "One computer acts as the SERVER (host), waiting for connections"
- "The other is the CLIENT, connecting to the host's IP address"
- "They send text messages back and forth like 'SHOT:3,4' and 'RESULT:HIT'"
- "It's like texting, but for game moves!"

**"Why don't we see enemy ships?"**
- "That's the whole game! You have to find them by shooting"
- "The enemy board only shows YOUR attacks (hits and misses)"
- "Your board shows YOUR ships and THEIR attacks"

**"How does it know whose turn it is?"**
- "The host always goes first"
- "After you shoot, the game waits for the opponent's result"
- "Then it switches turns"
- "The status bar at the top shows whose turn it is"

## 🎉 Have Fun!

You now have a fully functional networked Battleship game!

**Tips:**
- Start with localhost to test
- Then try with a friend on same Wi-Fi
- Read the game log - it tells you everything
- The code is well-commented if you want to learn

**Happy gaming! ⚓🚢**
