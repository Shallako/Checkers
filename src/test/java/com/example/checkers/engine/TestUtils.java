package com.example.checkers.engine;

import java.util.ArrayList;
import java.util.List;

public final class TestUtils {
    private TestUtils() {
    }

    public static GameState emptyState(Variant variant, Color toMove) {
        GameState state = new GameState(variant);
        Board board = state.getBoard();
        for (int r = 1; r <= board.getSize(); r++) {
            for (int c = 1; c <= board.getSize(); c++) {
                board.set(new Position(r, c), null);
            }
        }
        state.setToMove(toMove);
        return state;
    }

    public static Move findMove(List<Move> moves, String notation) {
        for (Move move : moves) {
            if (move.toNotation().equalsIgnoreCase(notation)) {
                return move;
            }
        }
        return null;
    }

    public static List<String> notations(List<Move> moves) {
        List<String> values = new ArrayList<>();
        for (Move move : moves) {
            values.add(move.toNotation());
        }
        return values;
    }
}
