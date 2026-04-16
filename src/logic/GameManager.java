package logic;

import game.GameMode;
import model.BotPlayer;
import model.Player;
import model.Tile;

import java.awt.Color;

public class GameManager {
    private final int rows;
    private final int cols;
    private Tile[][] map;
    private Player player1;
    private Player player2;
    private BotPlayer bot;
    private GameMode mode;
    private String winnerText = "";

    public GameManager(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    public void initGame(GameMode mode) {
        this.mode = mode;
        this.winnerText = "";

        map = new Tile[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                long crackDelay = 700 + (long) (Math.random() * 1500);
                long breakDelay = 500 + (long) (Math.random() * 1500);
                map[i][j] = new Tile(i, j, crackDelay, breakDelay);
            }
        }

        player1 = new Player("Người chơi 1", 0, 0, Color.RED);

        if (mode == GameMode.TWO_PLAYERS) {
            player2 = new Player("Người chơi 2", rows - 1, cols - 1, Color.BLUE);
            bot = null;
        } else {
            player2 = null;
            bot = new BotPlayer("Máy", rows - 1, cols - 1, Color.MAGENTA);
        }
    }

    public boolean isGameOver() {
        if (mode == GameMode.TWO_PLAYERS) {
            if (!player1.isAlive() && !player2.isAlive()) {
                winnerText = "Hòa! Cả hai cùng rơi.";
                return true;
            }
            if (!player1.isAlive()) {
                winnerText = "Người chơi 2 thắng!";
                return true;
            }
            if (!player2.isAlive()) {
                winnerText = "Người chơi 1 thắng!";
                return true;
            }
        } else {
            if (!player1.isAlive() && bot != null && !bot.isAlive()) {
                winnerText = "Hòa! Bạn và máy cùng thua.";
                return true;
            }
            if (!player1.isAlive()) {
                winnerText = "Bạn thua!";
                return true;
            }
            if (bot != null && !bot.isAlive()) {
                winnerText = "Bạn thắng!";
                return true;
            }
        }
        return false;
    }

    public Tile[][] getMap() {
        return map;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public BotPlayer getBot() {
        return bot;
    }

    public GameMode getMode() {
        return mode;
    }

    public String getWinnerText() {
        return winnerText;
    }
}