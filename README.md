# Snake Multiplayer - Concurrent and Distributed Programming Project

## 🐍 Project Overview
A beautiful terminal-based multiplayer Snake game built with Java, featuring real-time networking, ANSI color graphics, and Unicode characters for a stunning visual experience.

## ✨ Features
- **Multiplayer Support**: 2-4 players can compete simultaneously
- **Beautiful Terminal UI**: Uses ANSI colors and Unicode characters
- **Real-time Networking**: Socket-based client-server architecture
- **Multiple Levels**: 2 different arena designs with varying difficulty
- **Dynamic Scoring**: Fruits with different point values (1, 3, 5, 7)
- **Collision Detection**: Walls, self, and other snakes
- **Live Scoreboard**: Real-time score updates and player status

## 🎮 Game Elements
- **Snake Head**: `●` (colored based on player)
- **Snake Body**: Player's letter (A, B, C, D)
- **Walls**: `▓` (red)
- **Fruits**: `①②③④⑤⑥⑦` (numbered based on value)

## 🚀 Quick Start

### Prerequisites
- **Java 17 or higher** (tested with Java 17)
- Terminal with ANSI color support
- Network connection for multiplayer

> ⚠️ **Important**: This project requires Java 17 or higher. If you encounter `UnsupportedClassVersionError`, upgrade your Java version.

### Compilation
```bash
# Compile all files
javac -d build -cp src src/**/*.java
```

### Running the Game

#### Start the Server
```bash
# Default port (5000)
./run_server.sh

# Custom port
./run_server.sh 6000
```

#### Start Client(s)
```bash
# Run in separate terminal windows
./run_client.sh
```

### Manual Execution
```bash
# Server
java -cp build server.GameServer [port]

# Client
java -cp build client.GameClient
```

## 🎯 How to Play

### Controls
- **Movement**: `W A S D` or Arrow Keys
- **Ready**: `R` (start the game when 2+ players connected)
- **Quit**: `Q`

### Game Rules
1. Connect 2-4 players to the server
2. Press `R` when ready to start
3. Control your snake to eat numbered fruits
4. Each fruit eaten increases your score by its value
5. Snake grows by the fruit's value
6. Avoid colliding with:
   - Walls (red borders)
   - Your own tail
   - Other snakes
7. Last snake alive or highest score wins!

## 🏗️ Project Structure
```
snake-pc2/
├── src/
│   ├── common/          # Shared data models
│   │   ├── Position.java
│   │   ├── Direction.java
│   │   ├── Snake.java
│   │   ├── Fruit.java
│   │   ├── GameState.java
│   │   └── protocol/     # Network messages
│   ├── server/          # Server implementation
│   │   ├── GameServer.java
│   │   ├── ClientHandler.java
│   │   └── GameLogic.java
│   ├── client/          # Client implementation
│   │   ├── GameClient.java
│   │   ├── NetworkManager.java
│   │   └── ui/          # Terminal UI
│   └── utils/           # Constants and utilities
├── build/               # Compiled classes
├── run_server.sh        # Server launch script
├── run_client.sh        # Client launch script
└── README.md

```

## 🌟 Levels

### Level 1 - Classic Arena
- Standard rectangular boundary
- Normal speed (150ms per move)
- 3-5 fruits active

### Level 2 - Advanced Arena
- Internal obstacles and walls
- Increased speed (100ms per move)
- 5-7 fruits active
- Complex layout with corridors

## 🔧 Technical Details

### Network Protocol
- TCP sockets for reliable communication
- Serialized Java objects for messages
- Server-authoritative game state
- Message types:
  - CONNECT/DISCONNECT
  - MOVE
  - GAME_STATE
  - FRUIT_EATEN
  - COLLISION
  - GAME_OVER

### Terminal Rendering
- ANSI escape sequences for colors
- Unicode box-drawing characters
- Cursor positioning for smooth updates
- 256-color terminal support

## 👥 Team
- 2-person group project
- Course: CC4P1 Concurrent and Distributed Programming
- Institution: School of Computer Science

## 📝 Requirements Met
- ✅ Java 17+ implementation
- ✅ Raw socket networking (no external libraries)
- ✅ Beautiful terminal interface
- ✅ Multiplayer support (2-4 players)
- ✅ 2 levels (as required for 2-person group)
- ✅ Collision detection
- ✅ Scoring system
- ✅ Network configuration (IP and port)

## 🐛 Troubleshooting

### Connection Issues
- Ensure server is running before starting clients
- Check firewall settings for port access
- Use `localhost` for local testing

### Display Issues
- Ensure terminal supports ANSI colors
- Resize terminal to at least 80x30 characters
- Use a modern terminal emulator

### Performance
- Close unnecessary applications
- Ensure stable network connection
- Reduce number of concurrent players if lagging

## 🎮 Client Versions

### Terminal Client
```bash
./run_client.sh
```
- ANSI color terminal interface
- Requires raw mode support
- Lightweight and fast

### GUI Client (Recommended)
```bash
./run_client_gui.sh
```
- Java Swing graphical interface
- Cross-platform (Windows/Linux/macOS)
- No terminal configuration needed
- Visual scoreboard and animations

---

## 🔧 Key Technical Solutions

### ObjectOutputStream Cache Management
The most critical bug fix: calling `out.reset()` after each message to prevent sending stale object references.

### Safe Spawn Positions
Players spawn at safe distances from walls (positions 10,5 / 30,5 / etc.) accounting for 4-segment snake bodies.

### Proper Serialization
`GameState.getSnakes()` returns `new ArrayList<>()` instead of collection views for consistent network serialization.

### GUI-First Initialization
Window created before network connection to ensure all state updates are received.

---

## 📚 Documentation

- **README.md** - Quick start guide (this file)
- **TECHNICAL_DOCUMENTATION.md** - Complete technical details, architecture, and solutions

---

## 📄 License
Academic project for educational purposes.