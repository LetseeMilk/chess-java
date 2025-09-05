package model;

public class Position {
    private int x;
    private char y;

    public Position(int x, char y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { 
        return x; 
    }
    public char getY() { 
        return y; 
    }

    public void setX(int x) { 
        this.x = x; 
    }
    public void setY(char y) { 
        this.y = y; 
    }

    public String toString() {
        return String.valueOf(y) + x;
    }
}