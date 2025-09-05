package model;

public class ChessPiece {
    public enum Type {
        PION, TOUR, CAVALIER, FOU, DAME, ROI
    }
    
    private Type type;
    private Position position;
    private String color;

    public ChessPiece(String name, Position position, String color) {
        this.type = Type.valueOf(name.toUpperCase());
        this.position = position;
        this.color = color;
    }

    public String getName() { return type.name(); }
    public Type getType() { return type; }
    public Position getPosition() { return position; }
    public String getColor() { return color; }

    @Override
    public String toString() {
        return color + " " + type.name() + " en " + position;
    }
}