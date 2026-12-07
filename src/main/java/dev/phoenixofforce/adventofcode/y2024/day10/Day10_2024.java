package dev.phoenixofforce.adventofcode.y2024.day10;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Day10_2024 implements Puzzle {

    long part2solution = 0;

    @Override
    public Object solvePart1(PuzzleInput input) {
        long out = 0;
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                char c = input.getChar(x, y);
                if (c != '0') continue;

                List<List<Vec3L>> allPaths = findAllPaths(input, new Vec3L(x, y));
                out += allPaths.stream().map(List::getLast).distinct().count();
                part2solution += allPaths.size();
            }
        }

        return out;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return part2solution;
    }

    private List<List<Vec3L>> findAllPaths(PuzzleInput input, Vec3L start) {
        List<List<Vec3L>> allPaths = new ArrayList<>();
        List<List<Vec3L>> openPaths = new ArrayList<>();

        openPaths.add(List.of(start));

        while (!openPaths.isEmpty()) {
            List<Vec3L> path = openPaths.removeFirst();
            for (Vec3L next : getNextSteps(input, path.getLast())) {
                List<Vec3L> newPath = new ArrayList<>(path);
                newPath.add(next);

                if (input.getChar(next) == '9') allPaths.add(newPath);
                else openPaths.add(newPath);
            }
        }

        return allPaths;
    }

    private List<Vec3L> getNextSteps(PuzzleInput input, Vec3L current) {
        List<Vec3L> next = new ArrayList<>();
        int currentHeight = Integer.parseInt(input.getChar(current) + "");
        for (Vec3L p : Direction.getNeighbors4(current)) {
            if (!input.inbounds(p)) continue;
            int nextHeight = Integer.parseInt(input.getChar(p) + "");
            if (nextHeight != currentHeight + 1) continue;
            next.add(p);
        }
        return next;
    }
}
