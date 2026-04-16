package model;

public class Item {
    private int row;
    private int col;
    private String type;
    private boolean active;

    public Item(int row, int col, String type) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.active = true;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public String getType() {
        return type;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }
}