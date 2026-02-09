package com.example.checkers.engine;

import java.util.Objects;

public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public String toAlgebraic() {
        char file = (char) ('a' + (col - 1));
        return "" + file + row;
    }

    public static Position fromAlgebraic(String value, int size) {
        if (value == null || value.length() < 2) {
            throw new IllegalArgumentException("Invalid coordinate: " + value);
        }
        char file = Character.toLowerCase(value.charAt(0));
        if (file < 'a' || file >= 'a' + size) {
            throw new IllegalArgumentException("Invalid file: " + value);
        }
        String rankText = value.substring(1);
        int rank;
        try {
            rank = Integer.parseInt(rankText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid rank: " + value);
        }
        if (rank < 1 || rank > size) {
            throw new IllegalArgumentException("Rank out of range: " + value);
        }
        int col = (file - 'a') + 1;
        return new Position(rank, col);
    }

    public Position translate(int dr, int dc) {
        return new Position(row + dr, col + dc);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Position position = (Position) o;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toAlgebraic();
    }
}
