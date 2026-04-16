package logic;

import model.BotPlayer;
import model.Tile;

public class BotAI {
    private long lastMoveTime = 0;
    private final long moveDelay;

    public BotAI(long moveDelay) {
        this.moveDelay = moveDelay;
    }

    public void update(BotPlayer bot, Tile[][] map) {
        if (bot == null || !bot.isAlive()) return;

        long now = System.currentTimeMillis();
        if (now - lastMoveTime >= moveDelay) {
            bot.autoMove(map);
            lastMoveTime = now;
        }
    }
}
