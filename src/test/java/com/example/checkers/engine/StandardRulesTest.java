package com.example.checkers.engine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StandardRulesTest {
    private final MoveGenerator generator = new MoveGenerator();

    @Test
    void standardInitialPositionHasNonCaptureMovesOnly() {
        GameState state = new GameState(Variant.STANDARD);
        List<Move> moves = generator.legalMoves(state);
        assertFalse(moves.isEmpty());
        assertTrue(moves.stream().noneMatch(Move::isCapture));
    }

    @Test
    void standardForcesCaptureWhenAvailable() {
        GameState state = TestUtils.emptyState(Variant.STANDARD, Color.BLACK);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c5", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("b4", board.getSize()), new Piece(Color.WHITE, false));
        // Non-capture move exists (c5-b4 is occupied), but capture c5xa3 should be forced.
        List<Move> moves = generator.legalMoves(state);
        assertTrue(moves.stream().allMatch(Move::isCapture));
        assertNotNull(TestUtils.findMove(moves, "c5xa3"));
    }

    @Test
    void standardMultiCaptureSequenceGenerated() {
        GameState state = TestUtils.emptyState(Variant.STANDARD, Color.BLACK);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("e5", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("d4", board.getSize()), new Piece(Color.WHITE, false));
        board.set(Position.fromAlgebraic("b2", board.getSize()), new Piece(Color.WHITE, false));
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "e5xc3xa1"));
    }

    @Test
    void standardCaptureStopsOnKingRowEvenIfMoreCapturesPossible() {
        GameState state = TestUtils.emptyState(Variant.STANDARD, Color.BLACK);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("e3", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("d2", board.getSize()), new Piece(Color.WHITE, false));
        board.set(Position.fromAlgebraic("b2", board.getSize()), new Piece(Color.WHITE, false));
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "e3xc1"));
        assertTrue(moves.stream().noneMatch(move -> move.toNotation().equalsIgnoreCase("e3xc1xa3")));
        assertTrue(moves.stream().noneMatch(move -> move.getPath().size() > 2));
    }

    @Test
    void standardKingMovesOneSquareBackward() {
        GameState state = TestUtils.emptyState(Variant.STANDARD, Color.BLACK);
        Board board = state.getBoard();
        Piece king = new Piece(Color.BLACK, true);
        board.set(Position.fromAlgebraic("c3", board.getSize()), king);
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "c3-d4"));
        assertNotNull(TestUtils.findMove(moves, "c3-b4"));
    }

    @Test
    void engineAppliesStandardMoveAndPromotes() throws Exception {
        GameEngine engine = new GameEngine(new com.fasterxml.jackson.databind.ObjectMapper());
        GameState state = TestUtils.emptyState(Variant.STANDARD, Color.BLACK);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("b2", board.getSize()), new Piece(Color.BLACK, false));

        java.lang.reflect.Field field = GameEngine.class.getDeclaredField("state");
        field.setAccessible(true);
        field.set(engine, state);

        List<Move> moves = new MoveGenerator().legalMoves(state);
        Move move = TestUtils.findMove(moves, "b2-a1");
        assertNotNull(move);

        engine.applyMove(move);
        Piece promoted = board.get(Position.fromAlgebraic("a1", board.getSize()));
        assertNotNull(promoted);
        assertTrue(promoted.isKing(), "Expected a black king after promotion.");
    }
}
