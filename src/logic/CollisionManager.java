package logic;

import model.Player;
import model.Tile;
import model.TileState;

public class CollisionManager {
    public void checkPlayerDeath(Player player, Tile[][] map) {
        if (player == null || !player.isAlive()) return;

        int row = player.getRow();
        int col = player.getCol();

        if (map[row][col].getState() == TileState.BROKEN) {
            player.checkDeath(map);
        }
    }
}
