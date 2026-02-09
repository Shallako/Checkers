package com.example.checkers.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Move {
    private final List<Position> path;
    private final List<Position> captured;

    public Move(List<Position> path, List<Position> captured) {
        this.path = List.copyOf(path);
        this.captured = List.copyOf(captured);
    }

    public List<Position> getPath() {
        return path;
    }

    public List<Position> getCaptured() {
        return captured;
    }

    public boolean isCapture() {
        return !captured.isEmpty();
    }

    public int captureCount() {
        return captured.size();
    }

    public String toNotation() {
        String separator = isCapture() ? "x" : "-";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(path.get(i).toAlgebraic());
        }
        return sb.toString();
    }

    public boolean matchesPath(List<Position> otherPath) {
        if (otherPath.size() != path.size()) {
            return false;
        }
        for (int i = 0; i < path.size(); i++) {
            if (!Objects.equals(path.get(i), otherPath.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static Move simple(Position from, Position to) {
        List<Position> path = new ArrayList<>();
        path.add(from);
        path.add(to);
        return new Move(path, Collections.emptyList());
    }
}
