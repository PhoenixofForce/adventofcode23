package dev.phoenixofforce.adventofcode.y2024.day04;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;
import dev.phoenixofforce.adventofcode.solver.Vec3L;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class Day04_2024 implements Puzzle {

    private static final List<Vec3L> EIGHT_DIRECTIONS = List.of(
        new Vec3L(-1, -1),
        new Vec3L(-1, 0),
        new Vec3L(-1, 1),
        new Vec3L(0, -1),
        new Vec3L(0, 1),
        new Vec3L(1, -1),
        new Vec3L(1, 0),
        new Vec3L(1, 1));

    @Override
    public Object solvePart1(PuzzleInput input) {
        long xmasses = 0;

        for (int y = 0; y < input.getLines().size(); y++) {
            String line = input.getLines().get(y);
            for (int x = 0; x < line.length(); x++) {

                Vec3L xPos = new Vec3L(x, y);
                char currentChar = input.getChar(xPos);
                if (currentChar != 'X') continue;

                for (Vec3L dir : EIGHT_DIRECTIONS) {
                    Vec3L mPos = xPos.add(dir.mult(1));
                    Vec3L aPos = xPos.add(dir.mult(2));
                    Vec3L sPos = xPos.add(dir.mult(3));

                    if (input.getCharOrElseDot(mPos) != 'M') continue;
                    if (input.getCharOrElseDot(aPos) != 'A') continue;
                    if (input.getCharOrElseDot(sPos) != 'S') continue;

                    xmasses++;
                }
            }
        }

        return xmasses;
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        long xmasses = 0;

        for (int y = 0; y < input.getLines().size(); y++) {
            String line = input.getLines().get(y);
            for (int x = 0; x < line.length(); x++) {

                Vec3L aPos = new Vec3L(x, y);
                char currentChar = input.getChar(aPos);
                if (currentChar != 'A') continue;

                Vec3L topLeft = aPos.add(-1, -1);
                Vec3L bottomRight = aPos.add(1, 1);
                Vec3L topRight = aPos.add(1, -1);
                Vec3L bottomLeft = aPos.add(-1, 1);

                if ((input.getCharOrElseDot(topLeft) == 'M' && input.getCharOrElseDot(bottomRight) == 'S' ||
                    input.getCharOrElseDot(topLeft) == 'S' && input.getCharOrElseDot(bottomRight) == 'M') &&
                    (input.getCharOrElseDot(topRight) == 'M' && input.getCharOrElseDot(bottomLeft) == 'S' ||
                        input.getCharOrElseDot(topRight) == 'S' && input.getCharOrElseDot(bottomLeft) == 'M')

                ) {
                    xmasses++;
                }
            }
        }

        return xmasses;
    }

}
