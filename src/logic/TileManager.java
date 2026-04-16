package logic;

import model.BotPlayer;
import model.Player;
import model.Tile;

public class TileManager {
    private final Tile[][] map;

    public TileManager(Tile[][] map) {
        this.map = map;
    }

    public void updateOccupancy(Player player1, Player player2, BotPlayer bot) {
        boolean[][] occupiedNow = new boolean[map.length][map[0].length];

        if (player1 != null && player1.isAlive()) {
            occupiedNow[player1.getRow()][player1.getCol()] = true;
        }

        if (player2 != null && player2.isAlive()) {
            occupiedNow[player2.getRow()][player2.getCol()] = true;
        }

        if (bot != null && bot.isAlive()) {
            occupiedNow[bot.getRow()][bot.getCol()] = true;
        }

        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                map[i][j].setOccupied(occupiedNow[i][j]);
            }
        }
    }

    public void updateTiles() {
        for (Tile[] rows : map) {
            for (Tile tile : rows) {
                tile.update();
            }
        }
    }

    public Tile[][] getMap() {
        return map;
    }
}