package dev.phoenixofforce.adventofcode.y2024.day08;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day08_2024 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        return solve(input, false);
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return solve(input, true);
    }

    private long solve(PuzzleInput input, boolean part2) {
        List<Vec3L> allAntennas = new ArrayList<>();
        Map<Vec3L, Character> frequencies = new HashMap<>();
        Set<Vec3L> antinodes = new HashSet<>();

        for (int x = 0; x < input.width(); x++) {
            for (int y = 0; y < input.height(); y++) {
                Vec3L position = new Vec3L(x, y);
                char c = input.getChar(position);
                if (c == '.') continue;
                allAntennas.add(position);
                frequencies.put(position, c);
            }
        }

        for (int i = 1; i < allAntennas.size(); i++) {
            Vec3L firstAntenna = allAntennas.get(i);
            char firstFrequency = frequencies.get(firstAntenna);
            for (int j = 0; j < i; j++) {
                Vec3L secondAntenna = allAntennas.get(j);
                char secondFrequency = frequencies.get(secondAntenna);
                if (firstFrequency != secondFrequency) continue;

                long dx = firstAntenna.x - secondAntenna.x;
                long dy = firstAntenna.y - secondAntenna.y;

                Vec3L firstAntinode = new Vec3L(secondAntenna.x, secondAntenna.y);
                Vec3L secondAntinode = new Vec3L(firstAntenna.x, firstAntenna.y);

                if (!part2) {
                    firstAntinode = new Vec3L(firstAntinode.x - dx, firstAntinode.y - dy);
                    secondAntinode = new Vec3L(secondAntinode.x + dx, secondAntinode.y + dy);
                    if (input.inbounds(firstAntinode)) antinodes.add(firstAntinode);
                    if (input.inbounds(secondAntinode)) antinodes.add(secondAntinode);
                    continue;
                }

                while (input.inbounds(firstAntinode)) {
                    antinodes.add(firstAntinode);
                    firstAntinode = new Vec3L(firstAntinode.x - dx, firstAntinode.y - dy);
                }

                while (input.inbounds(secondAntinode)) {
                    antinodes.add(secondAntinode);
                    secondAntinode = new Vec3L(secondAntinode.x + dx, secondAntinode.y + dy);
                }
            }
        }

        return antinodes.size();
    }

}
