package com.example.checkers.engine;

public class Piece {
    private final Color color;
    private boolean king;

    public Piece(Color color, boolean king) {
        this.color = color;
        this.king = king;
    }

    public Color getColor() {
        return color;
    }

    public boolean isKing() {
        return king;
    }

    public void crown() {
        this.king = true;
    }

    public Piece copy() {
        return new Piece(color, king);
    }
}
