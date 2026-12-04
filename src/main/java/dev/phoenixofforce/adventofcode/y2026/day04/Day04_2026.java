package dev.phoenixofforce.adventofcode.y2026.day04;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class Day04_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        return input
            .getLines()
            .stream()
            .mapToInt(this::findShortestInstruction)
            .sum();
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        return findShortestInstruction(input.getFile());
    }

    private int findShortestInstruction(String line) {
        for (int i = 1; i < line.length(); i++) {
            if (satisfies(line, line.substring(0, i))) return i;
        }
        return line.length();
    }

    private boolean satisfies(String line, String instruction) {
        if (instruction.isBlank()) return false;
        Map<Integer, Character> map = new HashMap<>();
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '?') continue;
            int instructionIndex = i % instruction.length();

            if (!map.containsKey(instructionIndex)) {
                map.put(instructionIndex, line.charAt(i));
            }

            if (line.charAt(i) != map.get(instructionIndex)) return false;
        }
        return true;
    }
}
