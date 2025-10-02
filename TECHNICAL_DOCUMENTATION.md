# Technical Documentation - Snake Multiplayer Game
## Concurrent and Distributed Programming Implementation

---

## Table of Contents
1. [System Architecture Overview](#1-system-architecture-overview)
2. [Network Communication Protocol](#2-network-communication-protocol)
3. [Concurrency Model](#3-concurrency-model)
4. [Data Structures and Algorithms](#4-data-structures-and-algorithms)
5. [Terminal Rendering System](#5-terminal-rendering-system)
6. [Game State Management](#6-game-state-management)
7. [Collision Detection System](#7-collision-detection-system)
8. [Performance Optimizations](#8-performance-optimizations)
9. [Error Handling and Recovery](#9-error-handling-and-recovery)
10. [Implementation Challenges and Solutions](#10-implementation-challenges-and-solutions)

---

## 1. System Architecture Overview

### 1.1 High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         SYSTEM ARCHITECTURE                      │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Client 1   │     │  Client 2   │     │  Client N   │
│             │     │             │     │             │
│ ┌─────────┐ │     │ ┌─────────┐ │     │ ┌─────────┐ │
│ │   UI    │ │     │ │   UI    │ │     │ │   UI    │ │
│ └────┬────┘ │     │ └────┬────┘ │     │ └────┬────┘ │
│      │      │     │      │      │     │      │      │
│ ┌────▼────┐ │     │ ┌────▼────┐ │     │ ┌────▼────┐ │
│ │Network  │ │     │ │Network  │ │     │ │Network  │ │
│ │Manager  │ │     │ │Manager  │ │     │ │Manager  │ │
│ └────┬────┘ │     │ └────┬────┘ │     │ └────┬────┘ │
└──────┼──────┘     └──────┼──────┘     └──────┼──────┘
       │                   │                   │
       │     TCP/IP        │     TCP/IP        │
       └───────────────────┼───────────────────┘
                           │
                ┌──────────▼──────────┐
                │                     │
                │    GAME SERVER      │
                │                     │
                │  ┌───────────────┐  │
                │  │ClientHandlers │  │
                │  │   Pool        │  │
                │  └───────┬───────┘  │
                │          │          │
                │  ┌───────▼───────┐  │
                │  │  Game State   │  │
                │  │  Management   │  │
                │  └───────┬───────┘  │
                │          │          │
                │  ┌───────▼───────┐  │
                │  │  Game Logic   │  │
                │  │   Engine      │  │
                │  └───────────────┘  │
                └─────────────────────┘
```

### 1.2 Component Responsibilities

#### Server Components
- **GameServer**: Main server class, manages socket connections and game lifecycle
- **ClientHandler**: Individual thread per client, handles message I/O
- **GameLogic**: Core game rules, collision detection, scoring
- **GameState**: Centralized game state, thread-safe operations

#### Client Components
- **GameClient**: Main client class, connection management
- **NetworkManager**: Asynchronous message handling
- **GameRenderer**: Terminal UI rendering with ANSI codes
- **InputHandler**: Keyboard input processing

#### Shared Components
- **Message Protocol**: Serializable message classes
- **Data Models**: Position, Direction, Snake, Fruit
- **Constants**: Game configuration and terminal codes

### 1.3 Technology Stack

```
┌──────────────────────────────────────┐
│         TECHNOLOGY STACK             │
├──────────────────────────────────────┤
│ Language:     Java 17+               │
│ Networking:   java.net.Socket        │
│ Concurrency:  java.util.concurrent   │
│ Serialization: java.io.Serializable  │
│ UI:           ANSI/Swing GUI         │
│ Build:        javac (no external)    │
└──────────────────────────────────────┘
```

**System Requirements:**
- Java 17 or higher (tested with Java 17)
- Minimum 512MB RAM
- Network connectivity for multiplayer
- Terminal with ANSI support (for terminal client) or GUI support (Swing)

---

## 2. Network Communication Protocol

### 2.1 Message Flow Diagram

```
CLIENT                                          SERVER
  │                                               │
  ├──────────CONNECT(playerName)─────────────────►│
  │                                               │
  │◄──────────PLAYER_JOINED(playerId)─────────────┤
  │                                               │
  │◄──────────GAME_STATE(fullState)───────────────┤
  │                                               │
  ├──────────PLAYER_READY()───────────────────────►│
  │                                               │
  │◄──────────GAME_START(level)────────────────────┤
  │                                               │
  │                 GAME LOOP                     │
  ├──────────MOVE(direction)──────────────────────►│
  │                                               │
  │◄──────────GAME_STATE(update)───────────────────┤
  │                                               │
  │◄──────────FRUIT_EATEN(player,fruit)────────────┤
  │                                               │
  │◄──────────COLLISION(player,type)────────────────┤
  │                                               │
  │◄──────────GAME_OVER(winner)─────────────────────┤
  │                                               │
  ├──────────DISCONNECT()──────────────────────────►│
  │                                               │
```

### 2.2 Message Structure

```java
Message Class Structure:
┌─────────────────────────────────┐
│         Message Object          │
├─────────────────────────────────┤
│ - MessageType type              │
│ - String senderId               │
│ - long timestamp                │
│ - Map<String, Object> data      │
├─────────────────────────────────┤
│ + Serializable                  │
│ + Type-safe getters             │
│ + Dynamic data storage          │
└─────────────────────────────────┘
```

### 2.3 Protocol Implementation Details

#### Serialization Format
```
[ObjectOutputStream Header]
[Message Object]
  [MessageType enum]
  [senderId String]
  [timestamp long]
  [data HashMap]
    [key-value pairs]
[ObjectOutputStream Footer]
```

#### Message Types and Payloads

| MessageType | Direction | Payload | Purpose |
|------------|-----------|---------|---------|
| CONNECT | C→S | playerName | Initial connection |
| DISCONNECT | C→S | - | Clean disconnection |
| PLAYER_JOINED | S→C | playerId, playerName, bodyChar, color | New player notification |
| PLAYER_LEFT | S→C | playerId | Player disconnection notification |
| MOVE | C→S | direction | Movement command |
| GAME_STATE | S→C | gameState | Full state synchronization |
| FRUIT_EATEN | S→C | playerId, fruitId, value, newScore | Fruit collection event |
| COLLISION | S→C | playerId, collisionType | Collision notification |
| LEVEL_CHANGE | S→C | level | Level transition |
| GAME_START | S→C | level | Game initialization |
| GAME_OVER | S→C | winnerId, winnerName, finalScores | Game termination |
| PLAYER_READY | C→S | - | Ready signal |
| ERROR | S→C | message | Error notification |

---

## 3. Concurrency Model

### 3.1 Thread Architecture

```
┌────────────────────────────────────────────────────────┐
│                   SERVER THREADS                       │
├────────────────────────────────────────────────────────┤
│                                                        │
│  Main Thread                                           │
│  └─► ServerSocket.accept() [BLOCKING]                 │
│                                                        │
│  ClientThreadPool (CachedThreadPool)                  │
│  ├─► ClientHandler-1 Thread                          │
│  │   └─► ObjectInputStream.readObject() [BLOCKING]    │
│  ├─► ClientHandler-2 Thread                          │
│  │   └─► ObjectInputStream.readObject() [BLOCKING]    │
│  └─► ClientHandler-N Thread                          │
│      └─► ObjectInputStream.readObject() [BLOCKING]    │
│                                                        │
│  GameLoop Thread (ScheduledExecutor)                  │
│  └─► Every 150ms:                                     │
│      ├─► Update all snakes                           │
│      ├─► Check collisions                            │
│      ├─► Generate fruits                             │
│      └─► Broadcast state                             │
│                                                        │
└────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────┐
│                   CLIENT THREADS                       │
├────────────────────────────────────────────────────────┤
│                                                        │
│  Main Thread                                           │
│  └─► UI Rendering & User Interaction                  │
│                                                        │
│  NetworkReader Thread                                  │
│  └─► ObjectInputStream.readObject() [BLOCKING]        │
│                                                        │
│  InputHandler Thread                                   │
│  └─► BufferedReader.read() [POLLING]                  │
│                                                        │
└────────────────────────────────────────────────────────┘
```

### 3.2 Synchronization Mechanisms

#### Thread-Safe Data Structures
```java
// Server-side concurrent collections
Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
ExecutorService clientThreadPool = Executors.newCachedThreadPool();
ScheduledExecutorService gameLoop = Executors.newScheduledThreadPool(1);
```

#### Critical Sections
```
┌─────────────────────────────────────┐
│     SYNCHRONIZED OPERATIONS         │
├─────────────────────────────────────┤
│ • Snake position updates            │
│ • Fruit collection                  │
│ • Score modifications               │
│ • Client list modifications         │
│ • Game state transitions            │
└─────────────────────────────────────┘
```

### 3.3 Race Condition Prevention

#### Problem: Simultaneous Fruit Collection
```
Thread-1 (Player A)          Thread-2 (Player B)
        │                            │
    Check fruit                 Check fruit
    at (5,5)                    at (5,5)
        │                            │
    Fruit exists ✓              Fruit exists ✓
        │                            │
    Collect fruit               Collect fruit
        │                            │
    ❌ RACE CONDITION: Double collection
```

#### Solution: Atomic Operations
```java
public synchronized Fruit checkFruitCollision(Position head) {
    for (Fruit fruit : fruits) {
        if (fruit.getPosition().equals(head)) {
            fruits.remove(fruit);  // Atomic removal
            return fruit;
        }
    }
    return null;
}
```

---

## 4. Data Structures and Algorithms

### 4.1 Snake Data Structure

```
Snake Representation:
┌────────────────────────────────────┐
│            LinkedList               │
├────────────────────────────────────┤
│ HEAD → Pos(10,5) → Pos(9,5) → TAIL │
│         ↑                           │
│     O(1) insertion                  │
│                          O(1) removal│
└────────────────────────────────────┘

Why LinkedList?
- O(1) head insertion (movement)
- O(1) tail removal (non-eating movement)
- O(n) self-collision check
- Natural snake representation
```

### 4.2 Game Board Representation

```
2D Array Board State:
┌─────────────────────────────────────┐
│ int[][] walls = new int[20][40]     │
├─────────────────────────────────────┤
│ 1 1 1 1 1 1 1 1 1 1 1 1 1 ...       │
│ 1 0 0 0 0 0 0 0 0 0 0 0 0 ...       │
│ 1 0 0 0 S 0 0 F 0 0 0 0 0 ...       │
│ 1 0 0 0 S 0 0 0 0 0 0 0 0 ...       │
│ 1 0 0 0 S S S 0 0 0 0 0 0 ...       │
│ ...                                  │
└─────────────────────────────────────┘
Where: 1=Wall, 0=Empty, S=Snake, F=Fruit
```

### 4.3 Position and Movement Algorithm

```
Movement Calculation:
┌─────────────────────────────────────┐
│          Direction Vectors           │
├─────────────────────────────────────┤
│    UP:    (x, y-1)  ← row above     │
│    DOWN:  (x, y+1)  ← row below     │
│    LEFT:  (x-1, y)  ← column left   │
│    RIGHT: (x+1, y)  ← column right  │
└─────────────────────────────────────┘

Algorithm: Snake Movement
1. Get current head position
2. Calculate new head = head + direction_vector
3. Check collisions at new position
4. If valid:
   - Add new head to snake.body[0]
   - If no fruit eaten:
     - Remove tail (snake.body[last])
   - Else:
     - Keep tail (snake grows)
```

### 4.4 Fruit Generation Algorithm

```java
// Weighted Random Selection Algorithm
private int getRandomFruitValue() {
    double rand = random.nextDouble();  // [0.0, 1.0)
    double cumulative = 0;
    
    // Probability distribution:
    // Value 1: 40% (0.0 - 0.4)
    // Value 3: 30% (0.4 - 0.7)
    // Value 5: 20% (0.7 - 0.9)
    // Value 7: 10% (0.9 - 1.0)
    
    for (int i = 0; i < FRUIT_VALUES.length; i++) {
        cumulative += FRUIT_PROBABILITIES[i];
        if (rand < cumulative) {
            return FRUIT_VALUES[i];
        }
    }
    return FRUIT_VALUES[0];
}
```

---

## 5. Terminal Rendering System

### 5.1 ANSI Escape Sequence Architecture

```
Terminal Control Flow:
┌────────────────────────────────────────┐
│         ANSI Control Sequences         │
├────────────────────────────────────────┤
│                                        │
│  Clear Screen: ESC[2J                 │
│       ↓                                │
│  Move Cursor: ESC[row;colH            │
│       ↓                                │
│  Set Color: ESC[38;5;colorM           │
│       ↓                                │
│  Print Character: Unicode/ASCII       │
│       ↓                                │
│  Reset: ESC[0m                        │
│                                        │
└────────────────────────────────────────┘
```

### 5.2 Double Buffering Implementation

```
Rendering Pipeline:
┌─────────────────┐     ┌─────────────────┐
│   Game State    │────►│  Buffer Builder  │
└─────────────────┘     └─────────────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │   StringBuilder      │
                    │   (Off-screen)       │
                    └─────────────────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │   Atomic Write       │
                    │   System.out.print() │
                    └─────────────────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │   Terminal Display   │
                    └─────────────────────┘
```

### 5.3 Color System Implementation

```java
// 256-Color Mode Mapping
┌────────────────────────────────────────┐
│         Player Color Assignment         │
├────────────────────────────────────────┤
│ Player A: \033[38;5;46m  (Bright Green)│
│ Player B: \033[38;5;39m  (Bright Blue) │
│ Player C: \033[38;5;201m (Hot Pink)    │
│ Player D: \033[38;5;226m (Yellow)      │
├────────────────────────────────────────┤
│         Fruit Color Mapping            │
├────────────────────────────────────────┤
│ Value 1: \033[92m  (Light Green)       │
│ Value 3: \033[93m  (Light Yellow)      │
│ Value 5: \033[95m  (Light Magenta)     │
│ Value 7: \033[96m  (Light Cyan)        │
└────────────────────────────────────────┘
```

### 5.4 Unicode Character Rendering

```
Character Map:
┌─────────────────────────────────────┐
│      Unicode Box Drawing            │
├─────────────────────────────────────┤
│ ╔ (U+2554) - Top Left Corner        │
│ ╗ (U+2557) - Top Right Corner       │
│ ╚ (U+255A) - Bottom Left Corner     │
│ ╝ (U+255D) - Bottom Right Corner    │
│ ═ (U+2550) - Horizontal Line        │
│ ║ (U+2551) - Vertical Line          │
├─────────────────────────────────────┤
│      Game Elements                  │
├─────────────────────────────────────┤
│ ● (U+25CF) - Snake Head             │
│ █ (U+2588) - Snake Body (Full)      │
│ ▓ (U+2593) - Wall/Obstacle          │
│ ① (U+2460) - Fruit Value 1          │
│ ③ (U+2462) - Fruit Value 3          │
│ ⑤ (U+2464) - Fruit Value 5          │
│ ⑦ (U+2466) - Fruit Value 7          │
└─────────────────────────────────────┘
```

---

## 6. Game State Management

### 6.1 State Synchronization Model

```
State Update Cycle (150ms):
┌──────────────┐
│   Timer Tick │
└──────┬───────┘
       ▼
┌──────────────────────┐
│  1. Process Inputs   │
│  - Direction changes │
└──────┬───────────────┘
       ▼
┌──────────────────────┐
│  2. Update Positions │
│  - Move all snakes   │
└──────┬───────────────┘
       ▼
┌──────────────────────┐
│  3. Check Collisions │
│  - Walls, snakes     │
└──────┬───────────────┘
       ▼
┌──────────────────────┐
│  4. Process Events   │
│  - Fruit eating      │
│  - Deaths            │
└──────┬───────────────┘
       ▼
┌──────────────────────┐
│  5. Generate Fruits  │
│  - Maintain count    │
└──────┬───────────────┘
       ▼
┌──────────────────────┐
│  6. Broadcast State  │
│  - Send to clients   │
└──────────────────────┘
```

### 6.2 State Object Structure

```java
GameState Composition:
┌────────────────────────────────────┐
│           GameState                │
├────────────────────────────────────┤
│ Map<String, Snake> snakes          │
│ List<Fruit> fruits                 │
│ int[][] walls                      │
│ int width, height                  │
│ int level                          │
│ boolean gameRunning                │
│ long gameStartTime                 │
│ String winnerId                    │
├────────────────────────────────────┤
│ + Serializable                     │
│ + Thread-safe accessors            │
│ + Collision detection methods      │
│ + Random position generator        │
└────────────────────────────────────┘
```

### 6.3 State Transition Diagram

```
        ┌─────────────┐
        │   WAITING   │
        │  (Lobby)    │
        └──────┬──────┘
               │ 2+ Players
               │ All Ready
               ▼
        ┌─────────────┐
        │   STARTING  │
        │ (Initialize)│
        └──────┬──────┘
               │
               ▼
        ┌─────────────┐
     ┌─►│   RUNNING   │◄─┐
     │  │  (Gameplay) │  │
     │  └──────┬──────┘  │
     │         │         │
     │         ▼         │
     │  ┌─────────────┐  │
     │  │  COLLISION  │  │
     │  │  (Check)    │──┘
     │  └──────┬──────┘  Alive>1
     │         │
     │         │ Alive≤1
     │         ▼
     │  ┌─────────────┐
     │  │  GAME_OVER  │
     │  │  (Results)  │
     │  └──────┬──────┘
     │         │
     │         │ New Game
     └─────────┘
```

---

## 7. Collision Detection System

### 7.1 Collision Types and Detection

```
Collision Matrix:
┌──────────────────────────────────────────┐
│           Collision Detection            │
├──────────────────────────────────────────┤
│                                          │
│  Wall Collision:                         │
│  if (x < 0 || x >= width ||              │
│      y < 0 || y >= height ||             │
│      walls[y][x] == 1)                   │
│     → COLLISION                          │
│                                          │
│  Self Collision:                         │
│  for each segment in snake.body[1..n]:   │
│    if (head.equals(segment))             │
│      → COLLISION                         │
│                                          │
│  Snake-Snake Collision:                  │
│  for each other_snake in game:           │
│    for each segment in other_snake:      │
│      if (head.equals(segment))           │
│        → COLLISION                       │
│                                          │
│  Fruit Collection:                       │
│  for each fruit in fruits:               │
│    if (head.equals(fruit.position))      │
│      → COLLECT & GROW                    │
│                                          │
└──────────────────────────────────────────┘
```

### 7.2 Spatial Optimization

```
Naive Approach: O(n*m) for n snakes, m segments
Optimized: Early termination on first collision

┌─────────────────────────────────────┐
│      Collision Check Order          │
├─────────────────────────────────────┤
│ 1. Wall check (O(1))                │
│    ↓ Fast fail                      │
│ 2. Self collision (O(n))            │
│    ↓ Most common                    │
│ 3. Other snakes (O(n*m))            │
│    ↓ Most expensive                 │
│ 4. Fruit collection (O(f))          │
│    → Positive outcome                │
└─────────────────────────────────────┘
```

### 7.3 Edge Case Handling

```
Simultaneous Head-on Collision:
┌─────────────────────────────────────┐
│         Special Cases                │
├─────────────────────────────────────┤
│                                      │
│  Case 1: Head-on collision          │
│  Snake A: →→→●                      │
│  Snake B:     ●←←←                  │
│  Result: Both die                   │
│                                      │
│  Case 2: Cross collision            │
│  Snake A: ↓                         │
│           ↓                         │
│           ●→→→→ Snake B             │
│  Result: A dies (hits B's body)     │
│                                      │
│  Case 3: Same fruit target          │
│  Snake A→●← Snake B                 │
│         fruit                       │
│  Result: First in update order wins │
│                                      │
└─────────────────────────────────────┘
```

---

## 8. Performance Optimizations

### 8.1 Network Optimization

```
Message Batching:
┌─────────────────────────────────────┐
│    Inefficient: Multiple Messages    │
├─────────────────────────────────────┤
│ Send: MOVE                          │
│ Send: FRUIT_EATEN                   │
│ Send: COLLISION                     │
│ Send: GAME_STATE                    │
│ = 4 network calls                   │
├─────────────────────────────────────┤
│    Optimized: Single State Update   │
├─────────────────────────────────────┤
│ Send: GAME_STATE (includes all)     │
│ = 1 network call                    │
└─────────────────────────────────────┘
```

### 8.2 Rendering Optimization

```java
// Differential Rendering (Future Enhancement)
class RenderOptimization {
    char[][] previousFrame;
    char[][] currentFrame;
    
    void optimizedRender() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (currentFrame[y][x] != previousFrame[y][x]) {
                    // Only update changed cells
                    moveCursor(y, x);
                    print(currentFrame[y][x]);
                }
            }
        }
    }
}
```

### 8.3 Memory Management

```
Object Pooling Strategy:
┌─────────────────────────────────────┐
│      Current Implementation         │
├─────────────────────────────────────┤
│ • New Message objects per update    │
│ • New Position objects per move     │
│ • Garbage collection pressure       │
├─────────────────────────────────────┤
│      Optimization Potential          │
├─────────────────────────────────────┤
│ • Message object pool               │
│ • Position cache/flyweight          │
│ • Reusable StringBuilders           │
└─────────────────────────────────────┘
```

---

## 9. Error Handling and Recovery

### 9.1 Network Failure Handling

```
Connection Loss Recovery:
┌─────────────────────────────────────┐
│         Client Disconnect           │
├─────────────────────────────────────┤
│                                     │
│  try {                              │
│    readMessage()                    │
│  } catch (EOFException) {           │
│    → Clean disconnect               │
│    → Remove from game               │
│    → Notify others                 │
│  } catch (IOException) {            │
│    → Network failure                │
│    → Attempt graceful shutdown      │
│    → Clean up resources             │
│  } finally {                        │
│    → Close sockets                  │
│    → Remove from client list        │
│  }                                  │
│                                     │
└─────────────────────────────────────┘
```

### 9.2 Game State Recovery

```
State Consistency Guarantees:
┌─────────────────────────────────────┐
│      Consistency Mechanisms         │
├─────────────────────────────────────┤
│                                     │
│ 1. Server Authoritative:            │
│    - Server is single source        │
│    - Clients never modify state     │
│                                     │
│ 2. Atomic Operations:               │
│    - Synchronized methods           │
│    - ConcurrentHashMap              │
│                                     │
│ 3. Validation:                      │
│    - Bounds checking                │
│    - Null checks                    │
│    - State verification             │
│                                     │
│ 4. Graceful Degradation:            │
│    - Continue with fewer players    │
│    - Reset on critical error        │
│                                     │
└─────────────────────────────────────┘
```

### 9.3 Exception Hierarchy

```
Exception Handling Strategy:
┌─────────────────────────────────────┐
│         IOException                 │
│              ├─ EOFException        │
│              │   → Client left      │
│              ├─ SocketException     │
│              │   → Connection lost  │
│              └─ Other               │
│                  → Log & recover    │
│                                     │
│    ClassNotFoundException           │
│              → Protocol mismatch    │
│              → Disconnect client    │
│                                     │
│    NullPointerException            │
│              → Defensive coding     │
│              → State validation     │
│                                     │
│    InterruptedException            │
│              → Thread shutdown      │
│              → Clean termination    │
└─────────────────────────────────────┘
```

---

## 10. Implementation Challenges and Solutions

### 10.1 Challenge: Input Lag in Terminal

**Problem:**
```
User presses 'W' → System processes → Snake moves up
            ↑                              ↑
         T=0ms                         T=150ms
         
         150ms delay feels unresponsive
```

**Solution:**
```java
// Direction buffering
class Snake {
    Direction currentDirection;  // Current movement
    Direction nextDirection;     // Buffered input
    
    void setDirection(Direction newDir) {
        if (!currentDirection.isOpposite(newDir)) {
            nextDirection = newDir;  // Buffer the input
        }
    }
    
    void updateDirection() {
        currentDirection = nextDirection;  // Apply on next tick
    }
}
```

### 10.2 Challenge: Terminal Compatibility

**Problem:**
Different terminals support different ANSI codes

**Solution:**
```java
// Fallback rendering modes
enum RenderMode {
    FULL_UNICODE_COLOR,  // Modern terminals
    BASIC_COLOR,         // Basic ANSI support
    MONOCHROME          // No color support
}

// Adaptive rendering based on terminal capability
if (System.getenv("TERM").contains("256color")) {
    useFullColors();
} else {
    useBasicColors();
}
```

### 10.3 Challenge: Network Synchronization

**Problem:**
```
Client A: Move at T=100ms
Client B: Move at T=105ms
Server: Process at T=150ms

Who moved first?
```

**Solution:**
```java
// Server-side tick-based processing
class GameLoop {
    void update() {
        // Collect all moves for this tick
        List<Move> moves = collectPendingMoves();
        
        // Process in deterministic order
        moves.sort(by -> playerId);  // Consistent ordering
        
        // Apply all moves atomically
        for (Move move : moves) {
            applyMove(move);
        }
        
        // Broadcast single state update
        broadcastState();
    }
}
```

### 10.4 Challenge: Smooth Animation in Terminal

**Problem:**
Terminal updates cause flickering

**Solution:**
```java
// Double buffering technique
class Renderer {
    StringBuilder buffer = new StringBuilder();
    
    void render() {
        buffer.setLength(0);
        
        // Build entire frame in memory
        buffer.append(CLEAR_SCREEN);
        buffer.append(buildGameBoard());
        buffer.append(buildScoreboard());
        
        // Single atomic write
        System.out.print(buffer.toString());
        System.out.flush();
    }
}
```

### 10.5 Challenge: Fair Fruit Distribution

**Problem:**
Random placement might favor certain positions

**Solution:**
```java
// Weighted random with collision avoidance
Position getRandomEmptyPosition() {
    List<Position> emptyPositions = getAllEmptyPositions();
    
    if (emptyPositions.isEmpty()) {
        return null;  // Board full
    }
    
    // Fair random selection from available spots
    int index = random.nextInt(emptyPositions.size());
    return emptyPositions.get(index);
}
```

---

## Performance Metrics

### Theoretical Performance Analysis

```
┌─────────────────────────────────────────┐
│         Performance Metrics             │
├─────────────────────────────────────────┤
│                                         │
│ Network Overhead:                       │
│ • Message size: ~500 bytes              │
│ • Updates/sec: 6.67 (150ms interval)    │
│ • Bandwidth/client: ~3.3 KB/s           │
│ • 4 clients: ~13.2 KB/s total          │
│                                         │
│ CPU Complexity:                         │
│ • Game update: O(n*m)                   │
│   n=snakes, m=avg segments              │
│ • Collision: O(n²*m) worst case         │
│ • Rendering: O(w*h) terminal size       │
│                                         │
│ Memory Usage:                           │
│ • Server: ~10MB base                    │
│ • Per client: ~2MB                      │
│ • Game state: ~5KB                      │
│                                         │
│ Latency:                                │
│ • Input→Display: 150-300ms              │
│ • Network RTT: <50ms (LAN)              │
│ • Processing: <10ms                     │
│                                         │
└─────────────────────────────────────────┘
```

---

## Testing Strategy

### Test Coverage Areas

```
┌─────────────────────────────────────────┐
│           Test Coverage                 │
├─────────────────────────────────────────┤
│                                         │
│ Unit Tests:                            │
│ • Position calculations                 │
│ • Direction operations                  │
│ • Collision detection                   │
│ • Fruit generation                      │
│                                         │
│ Integration Tests:                      │
│ • Client-Server connection              │
│ • Message serialization                 │
│ • State synchronization                 │
│ • Multi-client scenarios                │
│                                         │
│ System Tests:                           │
│ • 4-player gameplay                     │
│ • Network failure recovery              │
│ • Performance under load                │
│ • Terminal compatibility                │
│                                         │
│ Edge Cases:                            │
│ • Simultaneous collisions               │
│ • Full board scenario                   │
│ • Rapid disconnections                  │
│ • Network packet loss                   │
│                                         │
└─────────────────────────────────────────┘
```

---

## Future Enhancements

### Potential Improvements

```
┌─────────────────────────────────────────┐
│      Enhancement Roadmap                │
├─────────────────────────────────────────┤
│                                         │
│ Performance:                            │
│ • Differential rendering                │
│ • Message compression                   │
│ • Object pooling                        │
│ • Spatial indexing for collisions       │
│                                         │
│ Features:                               │
│ • Spectator mode                        │
│ • Replay system                         │
│ • Power-ups                             │
│ • Custom maps                           │
│ • Tournament mode                       │
│                                         │
│ Technical:                              │
│ • WebSocket upgrade                     │
│ • Database for scores                   │
│ • Docker containerization               │
│ • CI/CD pipeline                        │
│                                         │
│ UI/UX:                                  │
│ • GUI client option                     │
│ • Sound effects                         │
│ • Animations                            │
│ • Mobile client                         │
│                                         │
└─────────────────────────────────────────┘
```

---

## Conclusion

This implementation demonstrates:

1. **Concurrent Programming**: Multi-threaded server handling multiple clients simultaneously
2. **Distributed Systems**: Client-server architecture with network communication
3. **Real-time Synchronization**: Consistent game state across distributed clients
4. **Performance Optimization**: Efficient algorithms and data structures
5. **Error Resilience**: Robust error handling and recovery mechanisms
6. **Clean Architecture**: Modular, maintainable code structure

The project successfully meets all requirements while maintaining code quality and performance standards suitable for a concurrent and distributed programming course.

---

## 11. Critical Bugs Fixed and Solutions

### 11.1 ObjectOutputStream Caching Issue

**Problem:**
When broadcasting GameState to multiple clients, the first client would receive outdated state (missing other players' snakes).

**Root Cause:**
`ObjectOutputStream` maintains an internal cache of serialized objects. When the same object reference is sent multiple times:
- First write: Serializes the complete object
- Subsequent writes: Sends only a reference to the cached version

This caused clients to receive references to stale GameState objects.

**Solution:**
```java
// ClientHandler.java
public void sendMessage(Message message) {
    out.writeObject(message);
    out.flush();
    out.reset(); // Clear cache - CRITICAL for correct serialization
}
```

The `reset()` method clears the ObjectOutputStream cache, forcing full serialization on every send.

---

### 11.2 GameState Collection Serialization

**Problem:**
`getSnakes()` returned `snakes.values()` - a view collection that doesn't serialize consistently.

**Solution:**
```java
// GameState.java
public Collection<Snake> getSnakes() {
    return new ArrayList<>(snakes.values()); // Return a copy for proper serialization
}
```

Creating a new ArrayList ensures consistent serialization across all network transmissions.

---

### 11.3 Safe Starting Positions

**Problem:**
Snakes spawned too close to walls, causing immediate collisions.

**Solution:**
```java
// GameServer.java - Safe spawn positions
switch (playerIndex % 4) {
    case 0: startPos = new Position(10, 5);          // Top-left, safe
    case 1: startPos = new Position(WIDTH - 10, 5);  // Top-right, safe
    case 2: startPos = new Position(10, HEIGHT - 6); // Bottom-left, safe
    case 3: startPos = new Position(WIDTH - 10, HEIGHT - 6); // Bottom-right, safe
}
```

Positions account for 4-segment snake body extending left from head position.

---

### 11.4 GUI Initialization Order

**Problem:**
GUI window created after network connection, missing initial state updates.

**Solution:**
```java
// GameClientGUI.java
// Create window FIRST
window = new GameWindow();
window.setVisible(true);

// THEN connect (window ready to receive updates)
connect(ip, port, name);
```

Ensures window is ready to process incoming GameState messages immediately.

---

### 11.5 Game Speed Configuration

**Problem:**
Initial speed too fast (150ms), causing difficult gameplay and instant collisions.

**Solution:**
```java
// Constants.java
public static final int GAME_SPEED_NORMAL = 800; // ~1.25 moves/second
```

Slower speed provides better gameplay experience and time for player reactions.

---

## Appendix A: Class Diagram

```
┌─────────────────────┐         ┌─────────────────────┐
│     GameServer      │────────►│    ClientHandler    │
├─────────────────────┤         ├─────────────────────┤
│ -serverSocket       │         │ -socket             │
│ -clients            │         │ -playerId           │
│ -gameState          │         │ -in/out streams     │
│ -gameLogic          │         ├─────────────────────┤
├─────────────────────┤         │ +start()            │
│ +start()            │         │ +sendMessage()      │
│ +handleMessage()    │         │ +close()            │
│ +broadcastMessage() │         └─────────────────────┘
└─────────────────────┘
         │
         │ uses
         ▼
┌─────────────────────┐         ┌─────────────────────┐
│     GameLogic       │────────►│     GameState       │
├─────────────────────┤         ├─────────────────────┤
│ -server             │         │ -snakes             │
│ -random             │         │ -fruits             │
├─────────────────────┤         │ -walls              │
│ +updateGame()       │         │ -level              │
│ +checkCollisions()  │         ├─────────────────────┤
│ +generateFruits()   │         │ +addSnake()         │
└─────────────────────┘         │ +checkCollision()   │
                                └─────────────────────┘
                                         △
                                         │ contains
                                         │
┌─────────────────────┐         ┌─────────────────────┐
│       Snake         │         │       Fruit         │
├─────────────────────┤         ├─────────────────────┤
│ -playerId           │         │ -position           │
│ -body               │         │ -value              │
│ -direction          │         │ -symbol             │
│ -score              │         ├─────────────────────┤
├─────────────────────┤         │ +getPosition()      │
│ +move()             │         │ +getValue()         │
│ +grow()             │         └─────────────────────┘
│ +checkCollision()   │
└─────────────────────┘
```

## Appendix B: Sequence Diagram - Game Start

```
Client A        Client B        Server          GameLogic
   │               │               │                │
   ├──CONNECT────────────────────►│                │
   │               │               ├──addSnake()───►│
   │◄──PLAYER_JOINED──────────────┤                │
   │               │               │                │
   │               ├──CONNECT─────►│                │
   │               │               ├──addSnake()───►│
   │◄──PLAYER_JOINED──────────────┤                │
   │◄──────────────PLAYER_JOINED───┤                │
   │               │               │                │
   ├──PLAYER_READY───────────────►│                │
   │               ├──PLAYER_READY►│                │
   │               │               ├──startGame()──►│
   │               │               │                │
   │◄──GAME_START──────────────────┤                │
   │◄──────────────GAME_START──────┤                │
   │               │               │                │
   │               │               │   Game Loop    │
   │               │               ├──updateGame()─►│
   │◄──GAME_STATE──────────────────┤◄───state──────┤
   │◄──────────────GAME_STATE──────┤                │
   │               │               │                │
```

---

*End of Technical Documentation*