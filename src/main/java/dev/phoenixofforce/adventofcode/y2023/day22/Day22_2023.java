package dev.phoenixofforce.adventofcode.y2023.day22;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day22_2023 implements Puzzle {

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode
    private static class Brick {

        private Vec3L first, second;

        public Brick(String line) {
            List<Vec3L> positions = Arrays.stream(line.split("~"))
                .map(p -> {
                    List<Integer> coords = Arrays.stream(p.split(","))
                        .map(Integer::parseInt)
                        .toList();
                    return new Vec3L(coords.get(0), coords.get(1), coords.get(2));
                }).toList();

            this.first = positions.getFirst();
            this.second = positions.getLast();
        }

        @Override
        public Brick clone() {
            return new Brick(first.clone(), second.clone());
        }

        boolean overlaps(Brick other) {
            return other.getFirst().x <= second.x && first.x <= other.getSecond().x &&
                other.getFirst().y <= second.y && first.y <= other.getSecond().y &&
                other.getFirst().z <= second.z && first.z <= other.getSecond().z;
        }
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        List<Brick> bricks = input.getLines().stream()
            .map(Brick::new)
            .sorted(Comparator.comparing(b -> b.getFirst().z))
            .toList();

        simulateFalling(bricks);

        long out = 0;
        for (Brick brick : bricks) {
            Brick brickButHigher = brick.clone();
            brickButHigher.setSecond(brickButHigher.getSecond().add(0, 0, 1));
            List<Brick> supports = bricks.stream().filter(e -> e != brick && e.overlaps(brickButHigher)).toList();

            boolean anyHasBrickAsOnlySupport = false;
            for (Brick supported : supports) {
                Brick supportedButMoreDown = supported.clone();
                supportedButMoreDown.setFirst(supportedButMoreDown.getFirst().add(0, 0, -1));

                List<Brick> supportedBy = bricks.stream()
                    .filter(e -> e != supported && e.overlaps(supportedButMoreDown)).toList();
                if (supportedBy.size() == 1) {
                    anyHasBrickAsOnlySupport = true;
                    break;
                }
            }
            if (!anyHasBrickAsOnlySupport) {
                out++;
            }
        }

        return out;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        List<Brick> bricks = input.getLines().stream()
            .map(Brick::new)
            .sorted(Comparator.comparing(b -> b.getFirst().z))
            .toList();

        simulateFalling(bricks);

        long out = 0;
        for (Brick brick : bricks) {
            List<Brick> simulation = new ArrayList<>(
                bricks.subList(0, bricks.size()).stream()
                    .map(Brick::clone).toList());
            simulation.remove(brick);

            simulateFalling(simulation);

            long fallen = 0;

            int offset = 0;
            for (int i = 0; i < bricks.size(); i++) {
                Brick b = bricks.get(i);
                if (b.equals(brick)) {
                    offset = 1;
                    continue;
                }

                if (!b.equals(simulation.get(i - offset))) fallen += 1;
            }

            out += fallen;
        }

        return out;
    }

    private void simulateFalling(List<Brick> bricks) {
        boolean changes = true;
        while (changes) {
            changes = false;
            for (int i = 0; i < bricks.size(); i++) {
                Brick brick = bricks.get(i);
                if (brick.first.z == 1) continue;

                brick.setFirst(brick.getFirst().add(0, 0, -1));
                brick.setSecond(brick.getSecond().add(0, 0, -1));

                if (bricks.stream().anyMatch(b -> b != brick && b.overlaps(brick))) {
                    brick.setFirst(brick.getFirst().add(0, 0, 1));
                    brick.setSecond(brick.getSecond().add(0, 0, 1));
                } else {
                    changes = true;
                }
            }
        }
    }

}
