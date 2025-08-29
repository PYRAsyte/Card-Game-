# CoExistence - Multiplayer Card Game

## 🎮 About the Game
CoExistence is a **multiplayer card game** where two players compete by selecting different weapon cards. The game follows specific rules to determine the winner of each round and ultimately declares a game winner.

### Features:
- 🎨 **Beautiful GUI**
- 🔄 **Real-time multiplayer gameplay**
- 📜 **Auto-scrolling game log**
- 🏆 **Score tracking**
- 🔥 **Winning & losing screen**
- 🖱️ **Interactive buttons**

---

## 🚀 How to Run the Game

### 1️⃣ Compile the Code
Open a terminal in the project directory and run:
```sh
javac server/*.java client/*.java
```
### 2️⃣ Start the Server
Run:

```sh
java server.GameServer
```
You should see:
```sh
Server started on port 12345
```
### #️⃣ Start Two Clients
Open two separate terminals and run:

```sh

java client.GameGUI
```
Each instance represents one player.

### 🎮 How to Play
- Players take turns selecting Axe, Hammer, Sword, Arrow, or Pass.

- The game determines the round winner based on the card rules.

- The first player to reach 9 points or after 5 rounds wins.

- After the game, the screen will flash "YOU WIN" or "YOU LOSE".

- Press any key to exit.

### ⚙️ Server Commands (Admin Controls)
While the server is running, type:

```sh
players  # Shows connected players.
games    # Displays the number of active games.
exit     # Safely shuts down the server.
```
### 🎨 Game Features
- Dark Themed GUI
- Auto-Scrolling Game Log
- Real-Time Score Updates
- Winning/Losing Message on GUI
- Multiplayer Support

### 🛠️ File Structure
```bash
📂 CoExistenceGame
 ┣ 📂 client
 ┃ ┣ 📜 GameGUI.java       # The graphical interface for players
 ┃ ┣ 📜 GameClient.java    # Handles client-server communication
 ┣ 📂 server
 ┃ ┣ 📜 GameServer.java    # Manages player connections & matches
 ┃ ┣ 📜 ClientHandler.java # Handles each client’s communication
 ┃ ┣ 📜 GameLogic.java     # Implements the game rules & scoring
```
🏆 Game Rules
```
Card  ->	Beats
Axe ->	        Hammer
Hammer ->	Sword
Sword ->        Axe
Arrow ->	Always Wins!
Pass ->	        No Action
```

### 📌 Notes
The game requires at least two players to start.
If a player disconnects, the game ends immediately.

