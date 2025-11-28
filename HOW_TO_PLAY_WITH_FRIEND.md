# 🎮 How to Play Battleship with Your Friend

## 📦 Sharing the Game

### Option 1: Share the Entire Folder
1. Zip the `battleships` folder
2. Send it to your friend via:
   - Email
   - Google Drive / Dropbox
   - USB drive
   - WeTransfer
3. Friend extracts and opens in VS Code

### Option 2: GitHub (Recommended - We'll do this next!)
1. Push to GitHub
2. Friend clones the repository
3. Both of you always have the latest version

## 🌐 Connection Methods

### Method 1: Same Wi-Fi Network ⭐ EASIEST

**Prerequisites:** Both on the same Wi-Fi/network

**Steps:**
1. **You (Host):**
   - Run the game
   - Click "Host Game"
   - Look at the game log - it shows your IP (e.g., `192.168.1.50`)
   - Tell your friend this IP

2. **Friend (Client):**
   - Run the game
   - Click "Join Game"
   - Enter your IP: `192.168.1.50`
   - Press Enter

✅ **That's it! You're playing!**

---

### Method 2: Using Hamachi (For Internet Play) ⭐ RECOMMENDED

**Why Hamachi?** Creates a virtual LAN over the internet - no port forwarding needed!

**Setup (Both players):**
1. Download [Hamachi](https://www.vpn.net/) (free)
2. Install and create an account

**You (Host):**
1. Open Hamachi
2. Click "Create Network"
   - Network name: `battleship-game`
   - Password: (anything, e.g., `game123`)
3. Tell your friend the network name and password
4. Note your Hamachi IP (shown in Hamachi window, e.g., `25.x.x.x`)
5. Run Battleship game
6. Click "Host Game"

**Friend (Client):**
1. Open Hamachi
2. Click "Join Network"
   - Enter network name: `battleship-game`
   - Enter password: `game123`
3. Run Battleship game
4. Click "Join Game"
5. Enter your Hamachi IP (e.g., `25.x.x.x`)

✅ **Now you can play from anywhere!**

---

### Method 3: Using ngrok (Quick Internet Solution)

**Prerequisites:** You need to install ngrok

**Setup:**
```bash
# Install ngrok (Linux/Mac):
# Download from https://ngrok.com/download
# Or use snap:
sudo snap install ngrok

# Or download and extract manually
```

**You (Host):**
1. Run Battleship game first
2. Click "Host Game" - game starts waiting
3. Open a terminal and run:
   ```bash
   ngrok tcp 5000
   ```
4. ngrok shows something like:
   ```
   Forwarding: tcp://0.tcp.ngrok.io:12345 -> localhost:5000
   ```
5. Tell your friend: `0.tcp.ngrok.io:12345`

**Friend (Client):**
1. Run Battleship game
2. Click "Join Game"
3. Enter: `0.tcp.ngrok.io:12345` (the address you gave them)
4. Press Enter

✅ **Connected!**

**Note:** Free ngrok has a 2-hour limit, then you need to restart

---

### Method 4: Port Forwarding (Advanced)

**Only if other methods don't work**

**You (Host):**
1. Find your local IP:
   ```bash
   # Linux/Mac:
   ifconfig | grep "inet "
   # Or:
   hostname -I
   ```

2. Access your router (usually `192.168.1.1` or `192.168.0.1`)

3. Find "Port Forwarding" section

4. Forward:
   - External port: `5000`
   - Internal IP: Your computer's local IP
   - Internal port: `5000`
   - Protocol: TCP

5. Find your public IP:
   - Google "what is my ip"

6. Give your friend your public IP

**Friend (Client):**
1. Enter your public IP when joining

⚠️ **Security Note:** Remember to disable port forwarding after playing!

---

## 🐛 Troubleshooting

### "Connection refused"
- **Host must start first!** Click "Host Game" and wait for "Waiting for opponent..."
- Check firewall - allow Java through
- Verify IP address is correct

### "Connection timeout"
- You're not on the same network
- Firewall is blocking
- Try Hamachi instead

### "Can't find Java" or "No Run button"
Tell your friend to:
1. Install Java JDK 11 or higher
2. Install VS Code
3. Install "Extension Pack for Java" in VS Code

### Friend sees compile errors
Make sure they have ALL the files:
```
battleships/
├── src/
│   ├── BattleshipGame.java
│   ├── Board.java
│   ├── GamePanel.java
│   ├── NetworkManager.java
│   └── Ship.java
├── README.md
├── QUICKSTART.md
└── (other .md files)
```

---

## 🎯 Quick Reference

### I want to play NOW with minimal setup:
→ **Use Hamachi** (works from anywhere, easy setup)

### We're in the same room:
→ **Use same Wi-Fi** (easiest - no setup)

### Quick test over internet:
→ **Use ngrok** (no installation needed for friend)

### I understand networks:
→ **Port forwarding** (traditional method)

---

## 📱 Example Conversation with Friend

**You:** "Hey, let's play Battleship!"  
**Friend:** "Cool, how do I join?"

**You:** "First, download Hamachi from vpn.net and create an account"  
**Friend:** "Done"

**You:** "In Hamachi, I created a network called 'battleship-game' with password 'play123'"  
**Friend:** "Joined!"

**You:** "My Hamachi IP is 25.84.123.45 - I'm hosting now..."  
**Friend:** "Entering your IP... connected! Let's play! 🚢"

---

## 🎮 Game Tips

- **Host always goes first**
- **Watch the status bar** - Green = your turn, Red = wait
- **Read the game log** - it tells you everything
- **Be patient** - wait for the other player's move
- **Have fun!** 🎉

---

## 📝 Next Steps

After you've played a few games, you can:
1. Clean up the code together
2. Push to GitHub
3. Share the GitHub link with more friends
4. Everyone can contribute improvements!

**Ready to push to GitHub? Let me know and I'll help you set that up!** 🚀
