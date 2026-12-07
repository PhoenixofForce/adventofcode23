package dev.phoenixofforce.adventofcode.y2024.day18;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Dijkstra;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class Day18_2024 implements Puzzle {

    private static final int MAX_POS = 70;

    private static final int SIMULATION_SIZE = 1024;

    @Override
    public Object solvePart1(PuzzleInput input) {
        Vec3L start = new Vec3L(0, 0);
        Vec3L end = new Vec3L(MAX_POS, MAX_POS);
        Set<Vec3L> walls = getWalls(input);

        Dijkstra.End<Vec3L> path = Dijkstra.from(start)
            .to(end)
            .generateNextSteps(state -> getNextSteps(walls, state))
            .getFirst();

        for (int y = 0; y <= end.y; y++) {
            for (int x = 0; x <= end.x; x++) {
                Vec3L p = new Vec3L(x, y);
                char c = '.';
                if (walls.contains(p)) c = '#';
                if (path.getPath().stream().anyMatch(e -> e.equals(p))) c = 'O';
                System.out.print(c);
            }
            System.out.println();
        }

        return path.getDistance();
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        Vec3L start = new Vec3L(0, 0);
        Vec3L end = new Vec3L(MAX_POS, MAX_POS);

        for (int i = SIMULATION_SIZE + 1; i < input.getLines().size(); i++) {
            Set<Vec3L> walls = getWalls(input, i);

            Dijkstra.End<Vec3L> path = Dijkstra.from(start)
                .to(end)
                .generateNextSteps(state -> getNextSteps(walls, state))
                .getFirst();

            if (path.isEmpty()) {
                return input.getLines().get(i - 1);
            }
        }
        return 0;
    }

    private List<Vec3L> getNextSteps(Set<Vec3L> walls, Vec3L state) {
        List<Vec3L> out = new ArrayList<>();
        for (Vec3L p : Direction.getNeighbors4(state)) {
            if (p.x < 0 || p.x > MAX_POS) continue;
            if (p.y < 0 || p.y > MAX_POS) continue;
            if (walls.contains(p)) continue;
            out.add(p);
        }
        return out;
    }

    private Set<Vec3L> getWalls(PuzzleInput input) {
        return getWalls(input, SIMULATION_SIZE);
    }

    private Set<Vec3L> getWalls(PuzzleInput input, int limit) {
        return input.getLines().stream()
            .limit(limit)
            .map(e -> new Vec3L(Long.parseLong(e.split(",")[0]), Long.parseLong(e.split(",")[1])))
            .collect(Collectors.toSet());
    }

}
