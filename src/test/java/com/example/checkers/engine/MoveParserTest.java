package com.example.checkers.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MoveParserTest {
    private final MoveParser parser = new MoveParser(new ObjectMapper());

    @Test
    void parsesTextMoveAndCapture() {
        List<Position> move = parser.parseText("b6-a5", 8);
        assertEquals("b6", move.get(0).toAlgebraic());
        assertEquals("a5", move.get(1).toAlgebraic());

        List<Position> capture = parser.parseText("c5xb4xa3", 8);
        assertEquals(3, capture.size());
        assertEquals("c5", capture.get(0).toAlgebraic());
        assertEquals("a3", capture.get(2).toAlgebraic());
    }

    @Test
    void parsesJsonMove() {
        List<Position> move = parser.parseJson("{\"from\":\"b6\",\"to\":\"a5\"}", 8);
        assertEquals(2, move.size());
        assertEquals("b6", move.get(0).toAlgebraic());
        assertEquals("a5", move.get(1).toAlgebraic());
    }

    @Test
    void parsesJsonPath() {
        List<Position> move = parser.parseJson("{\"path\":[\"c5\",\"b4\",\"a3\"]}", 8);
        assertEquals(3, move.size());
        assertEquals("c5", move.get(0).toAlgebraic());
        assertEquals("a3", move.get(2).toAlgebraic());
    }

    @Test
    void rejectsInvalidCoordinate() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> parser.parseText("z9-a1", 8));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));
    }
}
