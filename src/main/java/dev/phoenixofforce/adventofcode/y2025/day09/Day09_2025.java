package dev.phoenixofforce.adventofcode.y2025.day09;

import dev.phoenixofforce.adventofcode.meta.ProgressLogger;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class Day09_2025 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        List<Vec3L> tiles = input.getLines()
            .stream()
            .map(line -> {
                String[] parts = line.split(",");
                return new Vec3L(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
            })
            .toList();

        long largestRect = 0;
        for (int i = 1; i < tiles.size(); i++) {
            for (int j = 0; j < i; j++) {
                Vec3L p1 = tiles.get(i);
                Vec3L p2 = tiles.get(j);

                long rect = (Math.max(p1.x, p2.x) - Math.min(p1.x, p2.x) + 1)
                    * (Math.max(p1.y, p2.y) - Math.min(p1.y, p2.y) + 1);
                log.info("{} and {} = {}", p1, p2, rect);
                if (rect > largestRect) largestRect = rect;
            }
        }

        return largestRect;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        List<Vec3L> redTiles = input.getLines()
            .stream()
            .map(line -> {
                String[] parts = line.split(",");
                return new Vec3L(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
            })
            .toList();

        Set<Vec3L> greenTiles = new HashSet<>();
        for (int i = 0; i < redTiles.size(); i++) {
            Vec3L current = redTiles.get(i);
            Vec3L next = redTiles.get((i + 1) % redTiles.size());

            for (long x = Math.min(current.x, next.x); x <= Math.max(current.x, next.x); x++) {
                for (long y = Math.min(current.y, next.y); y <= Math.max(current.y, next.y); y++) {
                    greenTiles.add(new Vec3L(x, y));
                }
            }
        }

        int count = 0;
        long max = (long) redTiles.size() * (redTiles.size() - 1) / 2;

        long largestRect = 0;
        for (int i = 1; i < redTiles.size(); i++) {
            for (int j = 0; j < i; j++) {
                Vec3L p1 = redTiles.get(i);
                Vec3L p2 = redTiles.get(j);

                long rect = (Math.max(p1.x, p2.x) - Math.min(p1.x, p2.x) + 1)
                    * (Math.max(p1.y, p2.y) - Math.min(p1.y, p2.y) + 1);
                if (rect > largestRect && inbounds(redTiles, greenTiles, p1, p2)) largestRect = rect;

                count++;
                ProgressLogger.log(max, count, largestRect);
            }
        }

        return largestRect;
    }

    private boolean inbounds(List<Vec3L> redTiles, Set<Vec3L> greenTiles, Vec3L current, Vec3L next) {
        for (long x = Math.min(current.x, next.x); x <= Math.max(current.x, next.x); x++) {
            Vec3L p1 = new Vec3L(x, current.y);
            Vec3L p2 = new Vec3L(x, next.y);
            if (!inbounds(redTiles, greenTiles, p1)) return false;
            if (!inbounds(redTiles, greenTiles, p2)) return false;
        }
        for (long y = Math.min(current.y, next.y); y <= Math.max(current.y, next.y); y++) {
            Vec3L p1 = new Vec3L(current.x, y);
            Vec3L p2 = new Vec3L(next.x, y);
            if (!inbounds(redTiles, greenTiles, p1)) return false;
            if (!inbounds(redTiles, greenTiles, p2)) return false;
        }
        return true;
    }

    private Map<Vec3L, Boolean> cache = new HashMap<>();

    private boolean inbounds(List<Vec3L> redTiles, Set<Vec3L> greenTiles, Vec3L p) {
        if (greenTiles.contains(p)) return true;
        if (cache.containsKey(p)) return cache.get(p);

        boolean inside = false;
        for (int i = 0; i < redTiles.size(); i++) {
            Vec3L current = redTiles.get(i);
            Vec3L next = redTiles.get((i + 1) % redTiles.size());

            if ((current.y > p.y) != (next.y > p.y)) {
                double x = current.x + (double) ((p.y - current.y) * (next.x - current.x))
                    / (next.y - current.y);
                if (x > p.x) inside = !inside;
            }
        }

        cache.put(p, inside);
        return inside;
    }

}
