package dev.phoenixofforce.adventofcode.y2026.day06;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.ArrayUtils;
import dev.phoenixofforce.adventofcode.solver.Position;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Stream;

@Slf4j
@Component
public class Day06_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        Set<String> ids = new HashSet<>();
        Map<String, List<String>> connections = new HashMap<>();

        for (String line : input.getLines()) {
            String firstId = line.split("-")[0];
            String[] connectedTo = line.split("-")[1].split(",");

            ids.add(firstId);
            if (!connections.containsKey(firstId)) {
                connections.put(firstId, new ArrayList<>());
            }
            connections.get(firstId).addAll(Arrays.asList(connectedTo));

            for (String id : connectedTo) {
                ids.add(id);
                if (!connections.containsKey(id)) {
                    connections.put(id, new ArrayList<>());
                }
                connections.get(id).add(firstId);
            }
        }

        String[][] puzzle = solvePuzzle(ids, connections);
        return puzzle[puzzle.length / 2][puzzle.length / 2];
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        Set<String> ids = new HashSet<>();
        Map<String, List<String>> connections = new HashMap<>();

        for (String line : input.getLines()) {
            String firstId = line.split("-")[0];
            String[] connectedTo = line.split("-")[1].split(",");

            ids.add(firstId);
            if (!connections.containsKey(firstId)) {
                connections.put(firstId, new ArrayList<>());
            }
            connections.get(firstId).addAll(Arrays.asList(connectedTo));

            for (String id : connectedTo) {
                ids.add(id);
                if (!connections.containsKey(id)) {
                    connections.put(id, new ArrayList<>());
                }
                connections.get(id).add(firstId);
            }
        }

        Position id1 = new Position(47, 30);
        Position id2 = new Position(29, 59);
        Position id3 = new Position(56, 35);

        // First rotation
        String[][] puzzle = solvePuzzle(ids, connections);
        Optional<String> pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Second rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Third rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Fourth rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Flipped First rotation
        puzzle = flip(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Flipped Second rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Flipped Third rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        // Flipped Fourth rotation
        puzzle = rotate(puzzle);
        pos2026 = find2026Position(puzzle, id1, id2, id3);
        if (pos2026.isPresent()) return pos2026.get();

        throw new RuntimeException("This algorithm is wrong i guess :(");
    }

    private String[][] solvePuzzle(Set<String> nodes, Map<String, List<String>> connections) {
        int size = (int) Math.sqrt(nodes.size());
        String[][] out = new String[size][size];

        Set<String> leftToPlace = new HashSet<>(nodes);

        for (int x = 0; x < size; x++) {
            boolean isXOnEdge = x == 0 || x == size - 1;
            for (int y = 0; y < size; y++) {
                boolean isYOnEdge = y == 0 || y == size - 1;
                int degree = 4;
                if (isXOnEdge) degree--;
                if (isYOnEdge) degree--;

                int finalDegree = degree;
                Stream<String> fittingNodes = leftToPlace.stream()
                    .filter(e -> connections.get(e).size() == finalDegree);

                if (x > 0) {
                    String nodeLeft = out[x - 1][y];
                    fittingNodes = fittingNodes
                        .filter(e -> connections.get(e).contains(nodeLeft));
                }

                if (y > 0) {
                    String nodeOnTop = out[x][y - 1];
                    fittingNodes = fittingNodes
                        .filter(e -> connections.get(e).contains(nodeOnTop));
                }

                String nodeToPlace = fittingNodes.toList().getFirst();
                leftToPlace.remove(nodeToPlace);
                out[x][y] = nodeToPlace;

            }
        }

        log.info(ArrayUtils.toString(out));
        return out;
    }

    private Optional<String> find2026Position(String[][] puzzle, Position id1, Position id2, Position id3) {
        Map<String, Position> puzzleLocation = new HashMap<>();
        for (int x = 0; x < puzzle.length; x++) {
            for (int y = 0; y < puzzle.length; y++) {
                puzzleLocation.put(puzzle[x][y], new Position(x, y));
            }
        }

        Position realPosition1 = puzzleLocation.get("1");
        int dx = (int) (id1.getX() - realPosition1.getX());
        int dy = (int) (id1.getY() - realPosition1.getY());

        if (puzzleLocation.get("1").applyDirection(new int[] { dx, dy }).equals(id1)) {
            if (puzzleLocation.get("2").applyDirection(new int[] { dx, dy }).equals(id2)) {
                if (puzzleLocation.get("3").applyDirection(new int[] { dx, dy }).equals(id3)) {
                    Position pos = puzzleLocation.get("2026").applyDirection(new int[] { dx, dy });
                    return Optional.of(pos.getX() + "," + pos.getY());
                }
            }
        }
        return Optional.empty();
    }

    private String[][] rotate(String[][] puzzle) {
        String[][] out = new String[puzzle.length][puzzle.length];
        for (int x = 0; x < puzzle.length; x++) {
            for (int y = 0; y < puzzle.length; y++) {
                out[y][puzzle.length - x - 1] = puzzle[x][y];
            }
        }
        return out;
    }

    private String[][] flip(String[][] puzzle) {
        String[][] out = new String[puzzle.length][puzzle.length];
        for (int x = 0; x < puzzle.length; x++) {
            for (int y = 0; y < puzzle.length; y++) {
                out[puzzle.length - x - 1][y] = puzzle[x][y];
            }
        }
        return out;
    }

}
