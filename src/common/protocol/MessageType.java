package common.protocol;

import java.io.Serializable;

public enum MessageType implements Serializable {
    CONNECT,
    DISCONNECT,
    PLAYER_JOINED,
    PLAYER_LEFT,
    MOVE,
    GAME_STATE,
    FRUIT_EATEN,
    COLLISION,
    LEVEL_CHANGE,
    GAME_START,
    GAME_OVER,
    PLAYER_READY,
    CHAT,
    PING,
    PONG,
    ERROR
}