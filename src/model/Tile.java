package model;

public class Tile {
    private final int row;
    private final int col;

    private TileState state;

    private long crackRemaining;
    private long breakRemaining;

    private long lastUpdateTime;
    private boolean occupied;

    public Tile(int row, int col, long crackDelay, long breakDelay) {
        this.row = row;
        this.col = col;
        this.state = TileState.NORMAL;
        this.crackRemaining = crackDelay;
        this.breakRemaining = breakDelay;
        this.occupied = false;
        this.lastUpdateTime = 0;
    }

    public void setOccupied(boolean occupied) {
        if (this.occupied == occupied) {
            return;
        }

        this.occupied = occupied;

        if (occupied) {
            lastUpdateTime = System.currentTimeMillis();
        } else {
            if (state == TileState.NORMAL) {
                lastUpdateTime = 0;
            }
        }
    }

    public void update() {
        long now = System.currentTimeMillis();

        if (state == TileState.BROKEN) {
            return;
        }

        if (state == TileState.NORMAL) {
            if (!occupied) {
                return;
            }

            if (lastUpdateTime == 0) {
                lastUpdateTime = now;
                return;
            }

            long delta = now - lastUpdateTime;
            lastUpdateTime = now;

            crackRemaining -= delta;

            if (crackRemaining <= 0) {
                state = TileState.CRACKED;
                lastUpdateTime = now;
            }
        } else if (state == TileState.CRACKED) {
            if (lastUpdateTime == 0) {
                lastUpdateTime = now;
                return;
            }

            long delta = now - lastUpdateTime;
            lastUpdateTime = now;

            breakRemaining -= delta;

            if (breakRemaining <= 0) {
                state = TileState.BROKEN;
            }
        }
    }

    public boolean isWalkable() {
        return state != TileState.BROKEN;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public TileState getState() {
        return state;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public long getCrackRemaining() {
        return crackRemaining;
    }

    public long getBreakRemaining() {
        return breakRemaining;
    }
}