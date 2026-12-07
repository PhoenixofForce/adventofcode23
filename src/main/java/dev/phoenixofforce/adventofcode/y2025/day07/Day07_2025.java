package dev.phoenixofforce.adventofcode.y2025.day07;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class Day07_2025 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        Vec3L start = new Vec3L(0, 0);
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                if (input.getChar(x, y) == 'S') {
                    start = new Vec3L(x, y);
                }
                if (start.x != 0 && start.y != 0) break;
            }
            if (start.x != 0 && start.y != 0) break;
        }

        int splits = 0;
        Set<Vec3L> beams = new HashSet<>();
        beams.add(start);

        while (!beams.isEmpty()) {
            Set<Vec3L> newBeams = new HashSet<>();

            for (Vec3L beam : beams) {
                Vec3L newPosition = beam.add(Direction.SOUTH);
                if (!input.inbounds(newPosition)) continue;
                else if (input.getChar(newPosition) == '.') newBeams.add(newPosition);
                else if (input.getChar(newPosition) == '^') {
                    splits++;
                    for (Direction d : List.of(Direction.EAST, Direction.WEST)) {
                        Vec3L newSplitPosition = newPosition.add(d);
                        if (!input.inbounds(newSplitPosition)) continue;
                        newBeams.add(newSplitPosition);
                    }
                }
            }

            log.info("{}: {} -> {}", splits, beams.size(), newBeams.size());
            beams = newBeams;
        }

        return splits;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        Vec3L start = new Vec3L(0, 0);
        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                if (input.getChar(x, y) == 'S') {
                    start = new Vec3L(x, y);
                }
                if (start.x != 0 && start.y != 0) break;
            }
            if (start.x != 0 && start.y != 0) break;
        }

        return countRealities(input, start);
    }

    private Map<Vec3L, Long> cache = new HashMap<>();

    private long countRealities(PuzzleInput input, Vec3L beam) {
        if (cache.containsKey(beam)) return cache.get(beam);
        Vec3L newPosition = beam.add(Direction.SOUTH);
        long realities = 0;

        if (!input.inbounds(newPosition)) realities = 1;
        else if (input.getChar(newPosition) == '.') realities = countRealities(input, newPosition);
        else if (input.getChar(newPosition) == '^') {
            realities = countRealities(input, newPosition.add(Direction.WEST))
                + countRealities(input, newPosition.add(Direction.EAST));
        }

        cache.put(beam, realities);
        return realities;
    }

}
