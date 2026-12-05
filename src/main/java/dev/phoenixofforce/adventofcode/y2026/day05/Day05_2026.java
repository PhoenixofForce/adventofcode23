package dev.phoenixofforce.adventofcode.y2026.day05;

import dev.phoenixofforce.adventofcode.meta.Puzzle;
import dev.phoenixofforce.adventofcode.meta.PuzzleInput;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class Day05_2026 implements Puzzle {

    @Override
    public Object solvePart1(PuzzleInput input) {
        List<String> buttons = Arrays.stream(input.getFile().split(" ")).toList();

        Set<String> allStates = new HashSet<>();
        Set<String> lastStates = new HashSet<>();

        lastStates.add("0");

        for (int presses = 0; presses < 3; presses++) {
            Set<String> pressedStates = new HashSet<>();
            for (String state : lastStates) {
                if (allStates.contains(state)) continue;
                for (String button : buttons) {
                    String newState = modify(state, button);
                    pressedStates.add(newState);
                    log.info("{} + {} = {}", state, button, newState);
                }
            }
            allStates.addAll(lastStates);
            lastStates.clear();
            lastStates.addAll(pressedStates);
        }
        allStates.addAll(lastStates);

        return allStates.stream()
            .mapToLong(Long::parseLong)
            .sum();
    }

    @Override
    public Object solvePart2(PuzzleInput input) {
        List<String> buttons = Arrays.stream(input.getFile().split(" ")).toList();

        Set<String> allStates = new HashSet<>();
        Set<String> lastStates = new HashSet<>();

        lastStates.add("0");

        while (!lastStates.isEmpty()) {
            Set<String> pressedStates = new HashSet<>();
            for (String state : lastStates) {
                if (allStates.contains(state)) continue;
                for (String button : buttons) {
                    String newState = modify(state, button);
                    if (newState.length() > 4) continue;
                    pressedStates.add(newState);
                    log.info("{} + {} = {}", state, button, newState);
                }
            }
            allStates.addAll(lastStates);
            lastStates.clear();
            lastStates.addAll(pressedStates);
        }

        return allStates.stream()
            .mapToLong(Long::parseLong)
            .sum();
    }

    private String modify(String value, String button) {
        if ("[bksp]".equals(button)) {
            if (value.length() <= 1) return "0";
            return value.substring(0, value.length() - 1);
        }
        if (button.matches("\\[\\*\\d+]")) {
            long digit = Long.parseLong(button.substring(2, button.length() - 1));
            return Long.parseLong(value) * digit + "";
        }
        if (button.matches("\\[/\\d+]")) {
            long digit = Long.parseLong(button.substring(2, button.length() - 1));
            return Long.parseLong(value) / digit + "";
        }
        if (button.matches("\\[\\d+]")) {
            String digit = button.substring(1, button.length() - 1);
            if ("0".equals(value)) return digit;
            return value + digit;
        }
        if (button.contains("->")) {
            String instruction = button.substring(1, button.length() - 1);
            String digit1 = instruction.split("->")[0];
            String digit2 = instruction.split("->")[1];
            return value.replace(digit1, digit2);
        }
        if ("[oct]".equals(button)) {
            return Long.toOctalString(Long.parseLong(value));
        }
        throw new RuntimeException("Operator unknown");
    }

}
