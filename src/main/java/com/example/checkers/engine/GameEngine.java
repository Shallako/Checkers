package com.example.checkers.engine;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GameEngine {
    private final ObjectMapper objectMapper;
    private final MoveParser moveParser;
    private final MoveGenerator moveGenerator = new MoveGenerator();
    private final BoardPrinter boardPrinter;
    private final Random random = new Random();

    private GameState state;

    public GameEngine(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.moveParser = new MoveParser(objectMapper);
        this.boardPrinter = new BoardPrinter(objectMapper);
    }

    public void newGame(Variant variant, Color humanColor) {
        this.state = new GameState(variant);
        this.state.setHumanColor(humanColor);
        this.state.setWinner(null);
    }

    public boolean isGameOver() {
        return state.getWinner() != null;
    }

    public Color getWinner() {
        return state.getWinner();
    }

    public String getPrompt() {
        return "[" + state.getVariant() + " " + state.getToMove() + "]> ";
    }

    public String getBoardText() {
        return boardPrinter.toText(state);
    }

    public String getBoardJson() {
        return boardPrinter.toJson(state);
    }

    public List<Move> getLegalMoves() {
        return moveGenerator.legalMoves(state);
    }

    public boolean isAiTurn() {
        return state.getHumanColor() != null && state.getToMove() != state.getHumanColor();
    }

    public Move chooseAiMove() {
        List<Move> moves = getLegalMoves();
        if (moves.isEmpty()) {
            return null;
        }
        int maxCapture = moves.stream().mapToInt(Move::captureCount).max().orElse(0);
        List<Move> candidates = moves.stream()
            .filter(m -> m.captureCount() == maxCapture)
            .toList();
        return candidates.get(random.nextInt(candidates.size()));
    }

    public void applyMoveText(String text) {
        List<Position> path = moveParser.parseText(text, state.getBoard().getSize());
        applyMovePath(path);
    }

    public void applyMoveJson(String json) {
        List<Position> path = moveParser.parseJson(json, state.getBoard().getSize());
        applyMovePath(path);
    }

    private void applyMovePath(List<Position> path) {
        Move move = findLegalMove(path).orElseThrow(() -> new IllegalArgumentException("Move is not legal"));
        applyMove(move);
    }

    public void applyMove(Move move) {
        Board board = state.getBoard();
        List<Position> path = move.getPath();
        Position from = path.get(0);
        Position to = path.get(path.size() - 1);
        Piece piece = board.get(from);
        if (piece == null) {
            throw new IllegalArgumentException("No piece at start square");
        }
        board.set(from, null);
        for (Position cap : move.getCaptured()) {
            board.set(cap, null);
        }
        board.set(to, piece);

        if (!piece.isKing() && isKingRow(to, piece.getColor(), board.getSize())) {
            piece.crown();
        }

        Color next = state.getToMove().opposite();
        state.setToMove(next);
        updateWinner();
    }

    private Optional<Move> findLegalMove(List<Position> path) {
        List<Move> legal = getLegalMoves();
        for (Move move : legal) {
            if (move.matchesPath(path)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    private void updateWinner() {
        List<Move> legal = getLegalMoves();
        if (legal.isEmpty()) {
            state.setWinner(state.getToMove().opposite());
        }
    }

    private boolean isKingRow(Position position, Color color, int size) {
        return color == Color.WHITE ? position.row() == size : position.row() == 1;
    }
}
