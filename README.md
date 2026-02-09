# Checkers (Java 17 + Spring Boot CLI)

A playable CLI engine for:
- Standard (English/American) checkers
- International draughts

## Run

```
./gradlew bootRun
```

Requires Gradle 8+ (Spring Boot 3.3). The wrapper is pinned to Gradle 8.8. The build is configured to attach stdin so the CLI can accept commands.

## Tests

```
./gradlew test
```

## Commands (How To Play)

- `board`  Show the board in text so you can decide your next move.
- `board json`  Show the board state in JSON (useful for tooling or debugging).
- `moves`  List all legal moves for the current player (captures are enforced).
- `move b6-a5`  Make a normal non-capture move from `b6` to `a5`.
- `move b6xd4xf2`  Make a capture sequence: jump from `b6` to `d4` to `f2`.
- `move json {"from":"b6","to":"a5"}`  Same as a normal move, but in JSON.
- `move json {"path":["b6","d4","f2"]}`  Same as a capture sequence, but in JSON.
- `ai`  Ask the computer to make its move.
- `new standard [black|white]`  Start a Standard game; choose your color (default is black).
- `new international [black|white]`  Start an International game; choose your color (default is white).
- `quit`  Exit the game.

## Notes

- Coordinates are algebraic: `a1` is bottom-left from White's perspective and is a dark playable square.
- Standard uses an 8x8 board.
- International uses a 10x10 board.

## Rules implemented

- Standard: men move diagonally forward; kings move diagonally both ways; captures are mandatory and can chain; if a man reaches the king row during a capture, the move ends; no maximum-capture requirement.
- International: men move diagonally forward; men can capture backward; kings are flying (move/capture any distance diagonally); captures are mandatory and must maximize the number of pieces captured; pieces are removed at the end of a capturing sequence; White moves first.
