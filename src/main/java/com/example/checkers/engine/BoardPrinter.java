package com.example.checkers.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardPrinter {
    private final ObjectMapper objectMapper;

    public BoardPrinter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String toText(GameState state) {
        Board board = state.getBoard();
        int size = board.getSize();
        StringBuilder sb = new StringBuilder();
        sb.append("Variant: ").append(state.getVariant()).append("\n");
        sb.append("To move: ").append(state.getToMove()).append("\n");
        if (state.getWinner() != null) {
            sb.append("Winner: ").append(state.getWinner()).append("\n");
        }
        sb.append("   ");
        for (int c = 1; c <= size; c++) {
            sb.append((char) ('a' + (c - 1))).append(' ');
        }
        sb.append("\n");
        for (int r = size; r >= 1; r--) {
            sb.append(String.format("%2d ", r));
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                if (!board.isPlayable(pos)) {
                    sb.append(' ').append(' ');
                    continue;
                }
                Piece piece = board.get(pos);
                char symbol = '.';
                if (piece != null) {
                    symbol = piece.getColor() == Color.BLACK ? 'b' : 'w';
                    if (piece.isKing()) {
                        symbol = piece.getColor() == Color.BLACK ? 'B' : 'W';
                    }
                }
                sb.append(symbol).append(' ');
            }
            sb.append(String.format("%2d", r));
            sb.append("\n");
        }
        sb.append("   ");
        for (int c = 1; c <= size; c++) {
            sb.append((char) ('a' + (c - 1))).append(' ');
        }
        sb.append("\n");
        sb.append("Legend: b/w men, B/W kings, . empty dark square\n");
        return sb.toString();
    }

    public String toJson(GameState state) {
        Board board = state.getBoard();
        int size = board.getSize();
        Map<String, Object> json = new HashMap<>();
        json.put("variant", state.getVariant().name());
        json.put("size", size);
        json.put("currentPlayer", state.getToMove().name());
        json.put("humanColor", state.getHumanColor() == null ? null : state.getHumanColor().name());
        json.put("winner", state.getWinner() == null ? null : state.getWinner().name());
        json.put("a1Dark", board.isPlayable(new Position(1, 1)));

        List<List<String>> grid = new ArrayList<>();
        for (int r = size; r >= 1; r--) {
            List<String> row = new ArrayList<>();
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                if (!board.isPlayable(pos)) {
                    row.add(" ");
                    continue;
                }
                Piece piece = board.get(pos);
                String symbol = ".";
                if (piece != null) {
                    symbol = piece.getColor() == Color.BLACK ? "b" : "w";
                    if (piece.isKing()) {
                        symbol = piece.getColor() == Color.BLACK ? "B" : "W";
                    }
                }
                row.add(symbol);
            }
            grid.add(row);
        }
        json.put("grid", grid);

        List<Map<String, Object>> pieces = new ArrayList<>();
        for (int r = 1; r <= size; r++) {
            for (int c = 1; c <= size; c++) {
                Position pos = new Position(r, c);
                Piece piece = board.get(pos);
                if (piece != null) {
                    Map<String, Object> pieceJson = new HashMap<>();
                    pieceJson.put("color", piece.getColor().name());
                    pieceJson.put("king", piece.isKing());
                    pieceJson.put("pos", pos.toAlgebraic());
                    pieces.add(pieceJson);
                }
            }
        }
        json.put("pieces", pieces);

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to render JSON", ex);
        }
    }
}
