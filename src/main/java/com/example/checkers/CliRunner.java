package com.example.checkers;

import com.example.checkers.engine.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

@Component
public class CliRunner implements CommandLineRunner {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GameEngine engine = new GameEngine(objectMapper);

    @Override
    public void run(String... args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        printWelcome();
        engine.newGame(Variant.STANDARD, Color.BLACK);
        System.out.println(engine.getBoardText());

        while (true) {
            if (engine.isGameOver()) {
                System.out.println("Game over. Winner: " + engine.getWinner());
                System.out.println("Type 'new standard' or 'new international' to play again, or 'quit'.");
            }

            System.out.print(engine.getPrompt());
            String line = reader.readLine();
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                break;
            }

            if (line.equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }

            if (line.equalsIgnoreCase("board")) {
                System.out.println(engine.getBoardText());
                continue;
            }

            if (line.equalsIgnoreCase("board json")) {
                System.out.println(engine.getBoardJson());
                continue;
            }

            if (line.startsWith("new ")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    if (parts[1].equalsIgnoreCase("standard")) {
                        Color human = parts.length >= 3 ? Color.fromString(parts[2]) : Color.BLACK;
                        engine.newGame(Variant.STANDARD, human);
                        System.out.println(engine.getBoardText());
                        continue;
                    }
                    if (parts[1].equalsIgnoreCase("international")) {
                        Color human = parts.length >= 3 ? Color.fromString(parts[2]) : Color.WHITE;
                        engine.newGame(Variant.INTERNATIONAL, human);
                        System.out.println(engine.getBoardText());
                        continue;
                    }
                }
                System.out.println("Usage: new standard [black|white] OR new international [black|white]");
                continue;
            }

            if (line.equalsIgnoreCase("moves")) {
                List<Move> moves = engine.getLegalMoves();
                System.out.println("Legal moves: " + moves.size());
                for (Move move : moves) {
                    System.out.println("- " + move.toNotation());
                }
                continue;
            }

            if (line.equalsIgnoreCase("ai")) {
                if (!engine.isAiTurn()) {
                    System.out.println("It is not the computer's turn.");
                    continue;
                }
                Move move = engine.chooseAiMove();
                if (move == null) {
                    System.out.println("No legal moves.");
                    continue;
                }
                engine.applyMove(move);
                System.out.println("Computer played: " + move.toNotation());
                System.out.println(engine.getBoardText());
                continue;
            }

            if (line.startsWith("move json ")) {
                String json = line.substring("move json ".length()).trim();
                try {
                    engine.applyMoveJson(json);
                    System.out.println(engine.getBoardText());
                } catch (IllegalArgumentException ex) {
                    System.out.println("Illegal move: " + ex.getMessage());
                }
                continue;
            }

            if (line.startsWith("move ")) {
                String moveText = line.substring("move ".length()).trim();
                try {
                    engine.applyMoveText(moveText);
                    System.out.println(engine.getBoardText());
                } catch (IllegalArgumentException ex) {
                    System.out.println("Illegal move: " + ex.getMessage());
                }
                continue;
            }

            System.out.println("Unknown command. Type 'help' for commands.");
        }
    }

    private void printWelcome() {
        System.out.println("Checkers Engine (CLI)");
        System.out.println("Type 'help' for commands. Moves use coordinates like b6-a5 or b6xd4xf2.");
        System.out.println("Use 'move json {\"from\":\"b6\",\"to\":\"a5\"}' or 'move json {\"path\":[\"b6\",\"d4\",\"f2\"]}'.");
    }

    private void printHelp() {
        System.out.println("Commands:");
        System.out.println("  board                Show board (text)");
        System.out.println("  board json           Show board (json)");
        System.out.println("  moves                List legal moves");
        System.out.println("  move <notation>      Play a move in plaintext (e.g., b6-a5 or b6xd4xf2)");
        System.out.println("  move json <json>     Play a move in json");
        System.out.println("  ai                   Ask computer to move");
        System.out.println("  new standard [color] Start standard (English/American) rules, optional human color");
        System.out.println("  new international [color] Start international rules, optional human color");
        System.out.println("  quit                 Exit");
    }
}
