package com.example.checkers.engine;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private final Variant variant;
    private final int size;
    private final Piece[][] grid;
    private final int playableParity;

    public Board(Variant variant) {
        this.variant = variant;
        this.size = variant == Variant.STANDARD ? 8 : 10;
        this.grid = new Piece[size][size];
        this.playableParity = 0;
    }

    public int getSize() {
        return size;
    }

    public Variant getVariant() {
        return variant;
    }

    public boolean isPlayable(Position position) {
        if (!isWithin(position)) {
            return false;
        }
        int parity = (position.row() + position.col()) % 2;
        return parity == playableParity;
    }

    public boolean isWithin(Position position) {
        return position.row() >= 1 && position.row() <= size
            && position.col() >= 1 && position.col() <= size;
    }

    public Piece get(Position position) {
        return grid[position.row() - 1][position.col() - 1];
    }

    public void set(Position position, Piece piece) {
        grid[position.row() - 1][position.col() - 1] = piece;
    }

    public List<Position> positionsFor(Color color) {
        List<Position> positions = new ArrayList<>();
        for (int r = 1; r <= size; r++) {
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                Piece piece = get(pos);
                if (piece != null && piece.getColor() == color) {
                    positions.add(pos);
                }
            }
        }
        return positions;
    }

    public void initialize() {
        for (int r = 1; r <= size; r++) {
            for (int c = 1; c <= size; c++) {
                set(new Position(r, c), null);
            }
        }
        int rowsPerSide = variant == Variant.STANDARD ? 3 : 4;
        for (int r = 1; r <= rowsPerSide; r++) {
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                if (isPlayable(pos)) {
                    set(pos, new Piece(Color.WHITE, false));
                }
            }
        }
        for (int r = size - rowsPerSide + 1; r <= size; r++) {
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                if (isPlayable(pos)) {
                    set(pos, new Piece(Color.BLACK, false));
                }
            }
        }
    }

    public Board copy() {
        Board clone = new Board(variant);
        for (int r = 1; r <= size; r++) {
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                Piece piece = get(pos);
                clone.set(pos, piece == null ? null : piece.copy());
            }
        }
        return clone;
    }
}
