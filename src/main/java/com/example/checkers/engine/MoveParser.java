package com.example.checkers.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

public class MoveParser {
    private final ObjectMapper objectMapper;

    public MoveParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<Position> parseText(String text, int size) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Move text is empty");
        }
        String normalized = text.trim().toLowerCase();
        String[] parts;
        if (normalized.contains("x")) {
            parts = normalized.split("x");
        } else if (normalized.contains("-")) {
            parts = normalized.split("-");
        } else {
            throw new IllegalArgumentException("Use '-' for moves or 'x' for captures");
        }
        List<Position> path = new ArrayList<>();
        for (String part : parts) {
            path.add(Position.fromAlgebraic(part.trim(), size));
        }
        if (path.size() < 2) {
            throw new IllegalArgumentException("Move needs at least two squares");
        }
        return path;
    }

    public List<Position> parseJson(String json, int size) {
        try {
            JsonNode node = objectMapper.readTree(json);
            List<Position> path = new ArrayList<>();
            if (node.has("path")) {
                for (JsonNode item : node.get("path")) {
                    path.add(Position.fromAlgebraic(item.asText(), size));
                }
            } else if (node.has("sequence")) {
                for (JsonNode item : node.get("sequence")) {
                    path.add(Position.fromAlgebraic(item.asText(), size));
                }
            } else if (node.has("from") && node.has("to")) {
                path.add(Position.fromAlgebraic(node.get("from").asText(), size));
                path.add(Position.fromAlgebraic(node.get("to").asText(), size));
            } else {
                throw new IllegalArgumentException("JSON must include path, sequence, or from/to");
            }
            if (path.size() < 2) {
                throw new IllegalArgumentException("Move needs at least two squares");
            }
            return path;
        } catch (Exception ex) {
            if (ex instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) ex;
            }
            throw new IllegalArgumentException("Invalid JSON: " + ex.getMessage(), ex);
        }
    }
}
