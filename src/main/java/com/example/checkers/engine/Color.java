package com.example.checkers.engine;

public enum Color {
    BLACK,
    WHITE;

    public Color opposite() {
        return this == BLACK ? WHITE : BLACK;
    }

    public int forwardDirection() {
        return this == WHITE ? 1 : -1;
    }

    public static Color fromString(String value) {
        if (value == null) {
            return null;
        }
        if (value.equalsIgnoreCase("black")) {
            return BLACK;
        }
        if (value.equalsIgnoreCase("white")) {
            return WHITE;
        }
        throw new IllegalArgumentException("Unknown color: " + value);
    }
}
