package dev.phoenixofforce.adventofcode.y2026.day02;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import java.util.ArrayList;

@Slf4j
@Component
public class Day02_2026 implements Puzzle {

    private final String pattern = "roygbv";

    @Override
    public Object solvePart1(PuzzleInput input) {
        String program = input.getFile().strip();
        return walkRobot(program);
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        String program = input.getFile();
        program = program.chars()
                .mapToObj(e -> (char) e)
                .sorted((a, b) -> Integer.compare(pattern.indexOf(a), pattern.indexOf(b)))
                .map(e -> "" + e)
                .reduce("", (a, b) -> a + b);
        program = program.substring(0, program.lastIndexOf(program.charAt(0)) + 1) + new StringBuilder(program.substring(program.lastIndexOf(program.charAt(0)) + 1)).reverse();

        return walkRobot(program);
    }

    private int walkRobot(String program) {
        int position = 0;
        int distance = 0;

        for(char c: program.toCharArray()) {
            int nextPosition = pattern.indexOf(c);
            if(nextPosition <= position) nextPosition += pattern.length();

            distance += nextPosition - position;
            log.debug("{} +{} = {}", c, nextPosition - position, distance);
            position = nextPosition % pattern.length();
        }

        return distance;
    }
}
