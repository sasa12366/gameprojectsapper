package io.github.ovsyannikov;

public interface GameEndListener {
    void onGameEnd(boolean hasWon, int elapsedTime);
}
