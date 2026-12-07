package dev.phoenixofforce.adventofcode.y2024.day12;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day12_2024 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        Set<Vec3L> closed = new HashSet<>();

        long out = 0;
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                Vec3L current = new Vec3L(x, y);
                if (closed.contains(current)) continue;

                Set<Vec3L> currentBucket = createBucket(input, current);
                closed.addAll(currentBucket);
                out += calcValue(currentBucket);
            }
        }

        return out;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        Set<Vec3L> closed = new HashSet<>();

        long out = 0;
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                Vec3L current = new Vec3L(x, y);
                if (closed.contains(current)) continue;

                Set<Vec3L> currentBucket = createBucket(input, current);
                closed.addAll(currentBucket);
                out += calcValueWithSides(currentBucket);
            }
        }

        return out;
    }

    private Set<Vec3L> createBucket(PuzzleInput input, Vec3L start) {
        Set<Vec3L> bucket = new HashSet<>();
        List<Vec3L> open = new ArrayList<>();
        open.add(start);

        while (!open.isEmpty()) {
            Vec3L current = open.removeFirst();
            if (bucket.contains(current)) continue;
            bucket.add(current);

            for (Vec3L next : Direction.getNeighbors4(current)) {
                if (open.contains(next) || bucket.contains(next)) continue;
                if (!input.inbounds(next) || input.getChar(next) != input.getChar(current)) {
                    continue;
                }

                open.add(next);
            }
        }
        return bucket;
    }

    private long calcValue(Set<Vec3L> bucket) {
        long perimeter = 0;
        for (Vec3L current : bucket) {
            for (Vec3L next : Direction.getNeighbors4(current)) {
                if (!bucket.contains(next)) perimeter++;
            }
        }
        return perimeter * bucket.size();
    }

    private long calcValueWithSides(Set<Vec3L> bucket) {
        long sides = 0;
        for (Vec3L current : bucket) {

            List<Vec3L> sidesWithOtherPlots = new ArrayList<>();
            List<Vec3L> sidesOfPlot = Direction
                .getNeighbors4(current);
            for (Vec3L next : sidesOfPlot) {
                if (!bucket.contains(next)) sidesWithOtherPlots.add(next);
            }

            Vec3L top = new Vec3L(current.x, current.y - 1);
            Vec3L bottom = new Vec3L(current.x, current.y + 1);
            Vec3L left = new Vec3L(current.x - 1, current.y);
            Vec3L right = new Vec3L(current.x + 1, current.y);
            Vec3L topLeft = new Vec3L(current.x - 1, current.y - 1);
            Vec3L bottomRight = new Vec3L(current.x + 1, current.y + 1);
            Vec3L bottomLeft = new Vec3L(current.x - 1, current.y + 1);
            Vec3L topRight = new Vec3L(current.x + 1, current.y - 1);

            //Check for outer corner
            long[] adjacentCountToCornerCount = { 0, 0, 1, 2, 4 };
            if (sidesWithOtherPlots.size() == 2 && sidesWithOtherPlots.contains(top) &&
                sidesWithOtherPlots.contains(bottom)) sides += 0;
            else if (sidesWithOtherPlots.size() == 2 && sidesWithOtherPlots.contains(left) &&
                sidesWithOtherPlots.contains(right)) sides += 0;
            else sides += adjacentCountToCornerCount[sidesWithOtherPlots.size()];

            //Check for inner corners
            if (bucket.contains(left) && bucket.contains(top) && !bucket.contains(topLeft)) sides++;
            if (bucket.contains(right) && bucket.contains(top) && !bucket.contains(topRight)) sides++;
            if (bucket.contains(left) && bucket.contains(bottom) && !bucket.contains(bottomLeft)) sides++;
            if (bucket.contains(right) && bucket.contains(bottom) && !bucket.contains(bottomRight)) sides++;
        }

        return sides * bucket.size();
    }
}
