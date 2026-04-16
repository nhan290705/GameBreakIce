package model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotPlayer extends Player {
    private final Random random = new Random();

    public BotPlayer(String name, int row, int col, Color color) {
        super(name, row, col, color);
    }

    public void autoMove(Tile[][] map) {
        if (!alive) return;

        List<Direction> directions = new ArrayList<>();

        if (canMoveTo(row - 1, col, map)) directions.add(Direction.UP);
        if (canMoveTo(row + 1, col, map)) directions.add(Direction.DOWN);
        if (canMoveTo(row, col - 1, map)) directions.add(Direction.LEFT);
        if (canMoveTo(row, col + 1, map)) directions.add(Direction.RIGHT);

        if (!directions.isEmpty()) {
            Direction chosen = directions.get(random.nextInt(directions.size()));
            move(chosen, map);
        }
    }

    private boolean canMoveTo(int r, int c, Tile[][] map) {
        return r >= 0 && r < map.length
                && c >= 0 && c < map[0].length
                && map[r][c].isWalkable();
    }
}