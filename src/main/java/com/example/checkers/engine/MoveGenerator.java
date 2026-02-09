package com.example.checkers.engine;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MoveGenerator {
    public List<Move> legalMoves(GameState state) {
        Board board = state.getBoard();
        Color player = state.getToMove();
        List<Move> captures = new ArrayList<>();
        for (Position pos : board.positionsFor(player)) {
            Piece piece = board.get(pos);
            captures.addAll(captureMovesForPiece(board, pos, piece, state.getVariant()));
        }
        if (!captures.isEmpty()) {
            if (state.getVariant() == Variant.INTERNATIONAL) {
                int max = captures.stream().mapToInt(Move::captureCount).max().orElse(0);
                List<Move> filtered = new ArrayList<>();
                for (Move move : captures) {
                    if (move.captureCount() == max) {
                        filtered.add(move);
                    }
                }
                return filtered;
            }
            return captures;
        }
        List<Move> moves = new ArrayList<>();
        for (Position pos : board.positionsFor(player)) {
            Piece piece = board.get(pos);
            moves.addAll(nonCaptureMovesForPiece(board, pos, piece, state.getVariant()));
        }
        return moves;
    }

    private List<Move> captureMovesForPiece(Board board, Position start, Piece piece, Variant variant) {
        List<Move> result = new ArrayList<>();
        List<Position> path = new ArrayList<>();
        path.add(start);
        boolean capturedBlocks = variant == Variant.INTERNATIONAL;
        if (piece.isKing() && variant == Variant.INTERNATIONAL) {
            dfsFlyingKingCaptures(board, start, piece, path, new ArrayList<>(), new HashSet<>(), result, capturedBlocks, variant);
            return result;
        }
        dfsShortCaptures(board, start, piece, path, new ArrayList<>(), new HashSet<>(), result, capturedBlocks, variant);
        return result;
    }

    private void dfsShortCaptures(Board board,
                                  Position current,
                                  Piece piece,
                                  List<Position> path,
                                  List<Position> capturedList,
                                  Set<Position> capturedSet,
                                  List<Move> result,
                                  boolean capturedBlocks,
                                  Variant variant) {
        boolean found = false;
        for (int[] dir : captureDirections(piece, variant)) {
            Position mid = current.translate(dir[0], dir[1]);
            Position landing = current.translate(dir[0] * 2, dir[1] * 2);
            if (!board.isWithin(mid) || !board.isWithin(landing)) {
                continue;
            }
            if (!board.isPlayable(landing)) {
                continue;
            }
            if (isOccupied(board, landing, capturedSet, capturedBlocks)) {
                continue;
            }
            if (!isCapturableOpponent(board, mid, piece.getColor(), capturedSet, capturedBlocks)) {
                continue;
            }

            found = true;
            Set<Position> nextCapturedSet = new HashSet<>(capturedSet);
            nextCapturedSet.add(mid);
            List<Position> nextCapturedList = new ArrayList<>(capturedList);
            nextCapturedList.add(mid);
            List<Position> nextPath = new ArrayList<>(path);
            nextPath.add(landing);

            boolean stopOnCrown = variant == Variant.STANDARD
                && !piece.isKing()
                && isKingRow(landing, piece.getColor(), board.getSize());

            if (stopOnCrown) {
                result.add(new Move(nextPath, nextCapturedList));
            } else {
                dfsShortCaptures(board, landing, piece, nextPath, nextCapturedList, nextCapturedSet, result, capturedBlocks, variant);
            }
        }
        if (!found && path.size() > 1) {
            result.add(new Move(path, capturedList));
        }
    }

    private void dfsFlyingKingCaptures(Board board,
                                       Position current,
                                       Piece piece,
                                       List<Position> path,
                                       List<Position> capturedList,
                                       Set<Position> capturedSet,
                                       List<Move> result,
                                       boolean capturedBlocks,
                                       Variant variant) {
        boolean found = false;
        for (int[] dir : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
            Position scan = current.translate(dir[0], dir[1]);
            while (board.isWithin(scan) && !board.isPlayable(scan)) {
                scan = scan.translate(dir[0], dir[1]);
            }
            while (board.isWithin(scan) && !isOccupied(board, scan, capturedSet, capturedBlocks)) {
                scan = scan.translate(dir[0], dir[1]);
            }
            if (!board.isWithin(scan)) {
                continue;
            }
            if (!isCapturableOpponent(board, scan, piece.getColor(), capturedSet, capturedBlocks)) {
                continue;
            }
            Position landing = scan.translate(dir[0], dir[1]);
            while (board.isWithin(landing) && !board.isPlayable(landing)) {
                landing = landing.translate(dir[0], dir[1]);
            }
            while (board.isWithin(landing) && !isOccupied(board, landing, capturedSet, capturedBlocks)) {
                found = true;
                Set<Position> nextCapturedSet = new HashSet<>(capturedSet);
                nextCapturedSet.add(scan);
                List<Position> nextCapturedList = new ArrayList<>(capturedList);
                nextCapturedList.add(scan);
                List<Position> nextPath = new ArrayList<>(path);
                nextPath.add(landing);

                dfsFlyingKingCaptures(board, landing, piece, nextPath, nextCapturedList, nextCapturedSet, result, capturedBlocks, variant);
                landing = landing.translate(dir[0], dir[1]);
                while (board.isWithin(landing) && !board.isPlayable(landing)) {
                    landing = landing.translate(dir[0], dir[1]);
                }
            }
        }
        if (!found && path.size() > 1) {
            result.add(new Move(path, capturedList));
        }
    }

    private List<Move> nonCaptureMovesForPiece(Board board, Position start, Piece piece, Variant variant) {
        List<Move> moves = new ArrayList<>();
        if (piece.isKing() && variant == Variant.INTERNATIONAL) {
            for (int[] dir : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                Position step = start.translate(dir[0], dir[1]);
                while (board.isWithin(step) && !board.isPlayable(step)) {
                    step = step.translate(dir[0], dir[1]);
                }
                while (board.isWithin(step) && board.isPlayable(step) && board.get(step) == null) {
                    moves.add(Move.simple(start, step));
                    step = step.translate(dir[0], dir[1]);
                    while (board.isWithin(step) && !board.isPlayable(step)) {
                        step = step.translate(dir[0], dir[1]);
                    }
                }
            }
            return moves;
        }

        for (int[] dir : moveDirections(piece, variant)) {
            Position target = start.translate(dir[0], dir[1]);
            if (!board.isWithin(target) || !board.isPlayable(target)) {
                continue;
            }
            if (board.get(target) == null) {
                moves.add(Move.simple(start, target));
            }
        }
        return moves;
    }

    private int[][] moveDirections(Piece piece, Variant variant) {
        if (piece.isKing()) {
            return new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        }
        int forward = piece.getColor().forwardDirection();
        return new int[][]{{forward, 1}, {forward, -1}};
    }

    private int[][] captureDirections(Piece piece, Variant variant) {
        if (piece.isKing()) {
            return new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        }
        if (variant == Variant.INTERNATIONAL) {
            return new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        }
        int forward = piece.getColor().forwardDirection();
        return new int[][]{{forward, 1}, {forward, -1}};
    }

    private boolean isOccupied(Board board, Position position, Set<Position> captured, boolean capturedBlocks) {
        if (capturedBlocks && captured.contains(position)) {
            return true;
        }
        if (!capturedBlocks && captured.contains(position)) {
            return false;
        }
        return board.get(position) != null;
    }

    private boolean isCapturableOpponent(Board board, Position position, Color player, Set<Position> captured, boolean capturedBlocks) {
        if (captured.contains(position)) {
            return false;
        }
        Piece piece = board.get(position);
        return piece != null && piece.getColor() != player;
    }

    private boolean isKingRow(Position position, Color color, int size) {
        return color == Color.WHITE ? position.row() == size : position.row() == 1;
    }
}
