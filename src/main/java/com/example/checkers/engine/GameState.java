package com.example.checkers.engine;

public class GameState {
    private final Variant variant;
    private final Board board;
    private Color toMove;
    private Color humanColor;
    private Color winner;

    public GameState(Variant variant) {
        this.variant = variant;
        this.board = new Board(variant);
        this.board.initialize();
        this.toMove = variant == Variant.STANDARD ? Color.BLACK : Color.WHITE;
    }

    public Variant getVariant() {
        return variant;
    }

    public Board getBoard() {
        return board;
    }

    public Color getToMove() {
        return toMove;
    }

    public void setToMove(Color toMove) {
        this.toMove = toMove;
    }

    public Color getHumanColor() {
        return humanColor;
    }

    public void setHumanColor(Color humanColor) {
        this.humanColor = humanColor;
    }

    public Color getWinner() {
        return winner;
    }

    public void setWinner(Color winner) {
        this.winner = winner;
    }
}
