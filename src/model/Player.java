package model;

import java.awt.Color;

public class Player {
    protected String name;
    protected int row;
    protected int col;
    protected boolean alive;
    protected Color color;

    public Player(String name, int row, int col, Color color) {
        this.name = name;
        this.row = row;
        this.col = col;
        this.color = color;
        this.alive = true;
    }

    public void move(Direction direction, Tile[][] map) {
        if (!alive) return;

        int newRow = row;
        int newCol = col;

        switch (direction) {
            case UP -> newRow--;
            case DOWN -> newRow++;
            case LEFT -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow >= 0 && newRow < map.length
                && newCol >= 0 && newCol < map[0].length
                && map[newRow][newCol].isWalkable()) {
            row = newRow;
            col = newCol;
        }
    }

    public void checkDeath(Tile[][] map) {
        if (map[row][col].getState() == TileState.BROKEN) {
            alive = false;
        }
    }

    public String getName() {
        return name;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isAlive() {
        return alive;
    }

    public Color getColor() {
        return color;
    }
}