# 🎮 PLAY BATTLESHIP WITH YOUR FRIEND - SIMPLE STEPS

## 📥 First: Your Friend Needs to Get the Game

**Your friend does this ONCE:**

1. Go to: **https://github.com/baljeet1243/battleships**
2. Click the green **"Code"** button
3. Click **"Download ZIP"**
4. Extract the ZIP file
5. Open the folder in VS Code
6. Make sure they have Java installed

**OR using Git:**
```bash
git clone https://github.com/baljeet1243/battleships.git
cd battleships
```

---

## 🎯 Quick Play Guide (Same Wi-Fi)

### YOU (Host):
1. Open `BattleshipGame.java` in VS Code
2. Click **Run** button (▶️)
3. Click **"Host Game"**
4. Look at the **game log** (bottom of window)
5. Find your IP address (looks like `192.168.1.X`)
6. **Tell your friend this IP address**

### YOUR FRIEND (Client):
1. Open `BattleshipGame.java` in VS Code
2. Click **Run** button (▶️)
3. Click **"Join Game"**
4. Type your IP address (the one you told them)
5. Press Enter

### 🎉 NOW YOU'RE PLAYING!

---

## 🌐 Playing Over Internet (Use Hamachi)

**BOTH of you do this:**

### Step 1: Download Hamachi
1. Go to: **https://www.vpn.net/**
2. Download and install Hamachi (FREE)
3. Create an account

### Step 2: Create Network (YOU only)
1. Open Hamachi
2. Click **"Create a new network"**
3. Network ID: `battleship-game` (or anything you want)
4. Password: `play123` (or anything you want)
5. **Tell your friend** the network name and password
6. Look at your Hamachi IP (shows in Hamachi, like `25.X.X.X`)

### Step 3: Join Network (YOUR FRIEND only)
1. Open Hamachi
2. Click **"Join an existing network"**
3. Enter network ID: `battleship-game`
4. Enter password: `play123`
5. Now you see each other in Hamachi!

### Step 4: Play the Game
**YOU (Host):**
1. Run the game → Click "Host Game"
2. Wait for "Waiting for opponent..."

**YOUR FRIEND (Client):**
1. Run the game → Click "Join Game"
2. Enter your Hamachi IP (the `25.X.X.X` from Hamachi)
3. Press Enter

### 🎉 CONNECTED FROM ANYWHERE!

---

## 🎮 How to Play

- **Left Board** = Your ships (you see them)
- **Right Board** = Enemy waters (click to attack)
- **Status Bar** = Green (your turn) or Red (wait)
- **Game Log** = Shows what's happening

**Goal:** Click on enemy board to find and destroy all their ships!

---

## 🐛 Problems?

### "Connection refused"
- Host must click "Host Game" FIRST and wait
- Check you copied the IP correctly
- Try typing `localhost` if testing on same computer

### "Can't find Run button"
Tell your friend:
1. Install Java (JDK 11 or higher)
2. In VS Code, install: **"Extension Pack for Java"**
   - Click Extensions icon (left sidebar)
   - Search "Extension Pack for Java"
   - Click Install

### "Still can't connect"
- Make sure you're both on same Wi-Fi (for local play)
- OR both in same Hamachi network (for internet play)
- Turn off firewall temporarily to test

---

## 📱 Quick Text to Send Your Friend

```
Hey! Let's play Battleship!

1. Download from: https://github.com/baljeet1243/battleships
2. Open in VS Code
3. Download Hamachi from vpn.net
4. Join my Hamachi network:
   - Network: battleship-game
   - Password: play123
5. Run the game and enter my Hamachi IP when it asks

Let me know when you're ready!
```

---

## 🎯 Quick Reference

| Scenario | What You Do | What Friend Does |
|----------|-------------|------------------|
| **Same Room / Wi-Fi** | Host → Share local IP | Join → Enter your IP |
| **Over Internet** | Host → Share Hamachi IP | Join → Enter Hamachi IP |
| **Testing Alone** | Host in window 1 | Join with `localhost` in window 2 |

---

## ✨ Have Fun!

The host always goes first. Take turns clicking on the enemy board. First to sink all ships wins! 🚢💥

**Questions?** Check the `README.md` for more details!
