package com.example.checkers.engine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InternationalRulesTest {
    private final MoveGenerator generator = new MoveGenerator();

    @Test
    void internationalInitialPositionHasNonCaptureMovesOnlyAndWhiteToMove() {
        GameState state = new GameState(Variant.INTERNATIONAL);
        assertEquals(Color.WHITE, state.getToMove());
        List<Move> moves = generator.legalMoves(state);
        assertFalse(moves.isEmpty());
        assertTrue(moves.stream().noneMatch(Move::isCapture));
    }

    @Test
    void internationalMenCanCaptureBackward() {
        GameState state = TestUtils.emptyState(Variant.INTERNATIONAL, Color.WHITE);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c3", board.getSize()), new Piece(Color.WHITE, false));
        board.set(Position.fromAlgebraic("b2", board.getSize()), new Piece(Color.BLACK, false));
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "c3xa1"));
    }

    @Test
    void internationalFlyingKingsMoveMultipleSquares() {
        GameState state = TestUtils.emptyState(Variant.INTERNATIONAL, Color.WHITE);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c3", board.getSize()), new Piece(Color.WHITE, true));
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "c3-d4"));
        assertNotNull(TestUtils.findMove(moves, "c3-e5"));
        assertNotNull(TestUtils.findMove(moves, "c3-f6"));
    }

    @Test
    void internationalFlyingKingCaptureAllowsMultipleLandings() {
        GameState state = TestUtils.emptyState(Variant.INTERNATIONAL, Color.WHITE);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c3", board.getSize()), new Piece(Color.WHITE, true));
        board.set(Position.fromAlgebraic("e5", board.getSize()), new Piece(Color.BLACK, false));
        List<Move> moves = generator.legalMoves(state);
        assertNotNull(TestUtils.findMove(moves, "c3xg7"));
        assertNotNull(TestUtils.findMove(moves, "c3xh8"));
    }

    @Test
    void internationalMustChooseMaxCapture() {
        GameState state = TestUtils.emptyState(Variant.INTERNATIONAL, Color.WHITE);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c3", board.getSize()), new Piece(Color.WHITE, false));
        board.set(Position.fromAlgebraic("b4", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("d4", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("f6", board.getSize()), new Piece(Color.BLACK, false));

        List<Move> moves = generator.legalMoves(state);
        assertTrue(moves.stream().allMatch(Move::isCapture));
        // Two possible captures: c3xa5 (1) or c3xe5xg7 (2). Must choose max.
        assertNull(TestUtils.findMove(moves, "c3xa5"));
        assertNotNull(TestUtils.findMove(moves, "c3xe5xg7"));
    }

    @Test
    void internationalCaptureSequenceRemovesAllCapturedPiecesAfterApply() throws Exception {
        GameEngine engine = new GameEngine(new com.fasterxml.jackson.databind.ObjectMapper());
        GameState state = TestUtils.emptyState(Variant.INTERNATIONAL, Color.WHITE);
        Board board = state.getBoard();
        board.set(Position.fromAlgebraic("c3", board.getSize()), new Piece(Color.WHITE, false));
        board.set(Position.fromAlgebraic("d4", board.getSize()), new Piece(Color.BLACK, false));
        board.set(Position.fromAlgebraic("f6", board.getSize()), new Piece(Color.BLACK, false));

        java.lang.reflect.Field field = GameEngine.class.getDeclaredField("state");
        field.setAccessible(true);
        field.set(engine, state);

        Move move = TestUtils.findMove(generator.legalMoves(state), "c3xe5xg7");
        assertNotNull(move);
        engine.applyMove(move);

        assertNull(board.get(Position.fromAlgebraic("d4", board.getSize())));
        assertNull(board.get(Position.fromAlgebraic("f6", board.getSize())));
        assertNotNull(board.get(Position.fromAlgebraic("g7", board.getSize())));
    }
}
