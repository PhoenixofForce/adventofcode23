package dev.phoenixofforce.adventofcode.y2023.day16;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Direction;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.IntStream;

@Component
public class Day16_2023 implements Puzzle {

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode
    private static class Beam {

        private Vec3L pos;

        private Direction facing;
    }

    @Override
    public Object solvePart1(PuzzleInput input) {
        return solve(input, new Vec3L(0, 0), Direction.EAST);
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        long leftRightMax = IntStream.range(0, input.getLines().size())
            .parallel()
            .mapToLong(
                y -> Math.max(
                    solve(input, new Vec3L(0, y), Direction.EAST),
                    solve(input, new Vec3L(input.getLines().get(y).length() - 1, y), Direction.WEST)))
            .max().orElse(0);

        long topBottomMax = IntStream.range(0, input.getLines().get(0).length())
            .parallel()
            .mapToLong(
                x -> Math.max(
                    solve(input, new Vec3L(x, 0), Direction.SOUTH),
                    solve(input, new Vec3L(x, input.getLines().size() - 1), Direction.NORTH)))
            .max().orElse(0);

        return Math.max(leftRightMax, topBottomMax);
    }

    private long solve(PuzzleInput input, Vec3L startPos, Direction startDir) {
        Set<Beam> energized = new HashSet<>();
        List<Beam> beams = new ArrayList<>();
        beams.add(new Beam(startPos, startDir));

        while (!beams.isEmpty()) {
            for (int b = beams.size() - 1; b >= 0; b--) {
                Beam beam = beams.get(b);
                if (energized.stream()
                    .filter(bea -> bea.getPos().equals(beam.getPos()) && bea.getFacing() == beam.getFacing())
                    .count() > 0 ||
                    beam.getPos().x < 0 || beam.getPos().x >= input.getLines().get(0).length() ||
                    beam.getPos().y < 0 || beam.getPos().y >= input.getLines().size()) {

                    beams.remove(b);
                    continue;
                }
                energized.add(
                    new Beam(
                        new Vec3L(beam.getPos().x, beam.getPos().y),
                        beam.getFacing()));

                char c = input.getLines().get((int) beam.getPos().y).charAt((int) beam.getPos().x);
                if (c == '|' &&
                    List.of(Direction.EAST, Direction.WEST).contains(beam.facing)) {

                    beam.setFacing(Direction.NORTH);
                    beams.add(0, new Beam(beam.getPos().add(0, 1), Direction.SOUTH));
                    b++;
                } else if (c == '-' &&
                    List.of(Direction.NORTH, Direction.SOUTH).contains(beam.facing)) {

                        beam.setFacing(Direction.EAST);
                        beams.add(0, new Beam(beam.getPos().add(-1, 0), Direction.WEST));
                        b++;
                    } else if (c == '/') {
                        beam.setFacing(switch (beam.getFacing()) {
                            case EAST -> Direction.NORTH;
                            case SOUTH -> Direction.WEST;
                            case WEST -> Direction.SOUTH;
                            case NORTH -> Direction.EAST;
                        });
                    } else if (c == '\\') {
                        beam.setFacing(switch (beam.getFacing()) {
                            case EAST -> Direction.SOUTH;
                            case SOUTH -> Direction.EAST;
                            case WEST -> Direction.NORTH;
                            case NORTH -> Direction.WEST;
                        });
                    }

                Direction face = beam.getFacing();
                Vec3L newPos = beam.getPos().add(face.vec());
                beam.setPos(newPos);
            }
        }

        return energized.stream()
            .map(Beam::getPos)
            .distinct()
            .count();
    }

}
